/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.core.config.parser;

import ru.mousecray.mousecore.api.anno.MethodReturnsNonnullByDefault;
import ru.mousecray.mousecore.api.config.utils.ConfigSide;
import ru.mousecray.mousecore.api.config.utils.ConfigState;
import ru.mousecray.mousecore.api.config.utils.Constraint.ConstraintConditionType;
import ru.mousecray.mousecore.api.config.utils.Constraint.ConstraintType;
import ru.mousecray.mousecore.api.log.ConsoleColor;
import ru.mousecray.mousecore.api.log.LogPrefixes;
import ru.mousecray.mousecore.api.log.MouseLogger;
import ru.mousecray.mousecore.api.utils.MouseNumbers;
import ru.mousecray.mousecore.core.config.parser.ast.*;
import ru.mousecray.mousecore.core.config.parser.lexer.MocLexer;
import ru.mousecray.mousecore.core.config.parser.lexer.MocToken;
import ru.mousecray.mousecore.core.config.parser.lexer.MocTokenType;
import ru.mousecray.mousecore.core.config.parser.lexer.SourcePosition;

import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import java.util.*;

@ParametersAreNonnullByDefault
@MethodReturnsNonnullByDefault
public final class MocParser {
    @Nullable private final MouseLogger    logger;
    private final           List<MocToken> tokens;
    private                 int            cursor = 0;

    private final MocDocumentNode              document        = new MocDocumentNode();
    private final Map<Integer, MocSectionNode> sectionDepthMap = new HashMap<>();
    private final Deque<MocGroupNode>          groupStack      = new ArrayDeque<>();

    private           MocMetadata pendingMetadata  = new MocMetadata();
    @Nullable private MocNode     lastAppendedNode = null;

    public MocParser(String source, @Nullable MouseLogger logger) {
        this(new MocLexer(source).tokenize(), logger);
    }

    public MocParser(List<MocToken> tokens, @Nullable MouseLogger logger) {
        this.tokens = Objects.requireNonNull(tokens);
        this.logger = logger;
    }

    public MocDocumentNode parseDocument() {
        while (!isAtEnd()) {
            List<MocToken> lineTokens = readNextLogicalLine();
            if (lineTokens.isEmpty()) continue;

            try {
                parseLine(lineTokens);
            } catch (Exception e) {
                SourcePosition pos = lineTokens.get(0).position();
                logWarn("Failed to parse line at {0}: {1}", pos, e.getMessage());
            }
        }

        if (!pendingMetadata.isEmpty()) {
            for (String comment : pendingMetadata.getComments()) {
                document.addHeaderComment(comment);
            }
        }

        return document;
    }

    private List<MocToken> readNextLogicalLine() {
        List<MocToken> line = new ArrayList<>();
        while (!isAtEnd()) {
            MocToken token = peek();
            if (token.is(MocTokenType.NEWLINE)) {
                advance();
                break;
            }
            if (token.is(MocTokenType.EOF)) break;
            line.add(advance());
        }
        return line;
    }

    private void parseLine(List<MocToken> lineTokens) {
        int i     = 0;
        int depth = 0;

        while (i < lineTokens.size() && lineTokens.get(i).is(MocTokenType.SECTION_BORDER)) {
            depth++;
            i++;
        }

        if (i >= lineTokens.size()) {
            // Empty continuation line inside a multi-line parameter (depth is greater than param's depth)
            if (lastAppendedNode instanceof MocParameterNode paramNode && depth > paramNode.depth()) {
                appendMultilineContinuation(paramNode, "", true);
            }
            return;
        }

        MocToken       first   = lineTokens.get(i);
        SourcePosition linePos = first.position();

        // 1. File headers (⚑ Schema version / 🌏️ Language)
        if (first.is(MocTokenType.HEADER_SCHEMA)) {
            parseSchemaHeader(lineTokens, i + 1);
            return;
        }
        if (first.is(MocTokenType.HEADER_LANG)) {
            parseLanguageHeader(lineTokens, i + 1);
            return;
        }

        // 2. Closing a section and a group
        if (first.is(MocTokenType.SECTION_CORNER)) {
            closeSectionAtDepth(depth);
            pendingMetadata = new MocMetadata();
            lastAppendedNode = null;
            return;
        }
        if (first.is(MocTokenType.GROUP_CLOSE)) {
            if (!groupStack.isEmpty()) {
                groupStack.pop().setClosed(true);
            }
            pendingMetadata = new MocMetadata();
            lastAppendedNode = null;
            return;
        }

        // 3. Comment / metadata '︙'
        if (first.is(MocTokenType.COMMENT_PREFIX)) {
            parseCommentOrMetadata(lineTokens, i + 1, linePos);
            return;
        }

        // 4. State badges on the line
        Set<ConfigState> inlineStates = EnumSet.noneOf(ConfigState.class);
        while (i < lineTokens.size() && isStateBadge(lineTokens.get(i).type())) {
            inlineStates.add(resolveStateFromBadge(lineTokens.get(i).type()));
            i++;
        }
        if (i >= lineTokens.size()) return;

        MocToken decl = lineTokens.get(i);

        // 5. Declarations of sections, groups, parameters and disablers
        if (decl.is(MocTokenType.SECTION_START)) {
            parseSectionDeclaration(lineTokens, i + 1, depth, inlineStates, linePos);
        } else if (decl.is(MocTokenType.SECTION_DISABLER)) {
            parseSectionDisabler(lineTokens, i + 1, depth, inlineStates, linePos);
        } else if (decl.is(MocTokenType.GROUP_START)) {
            parseGroupDeclaration(lineTokens, i + 1, depth, inlineStates, linePos);
        } else if (decl.is(MocTokenType.GROUP_DISABLER)) {
            parseGroupDisabler(lineTokens, i + 1, depth, inlineStates, linePos);
        } else if (isParameterStartToken(decl.type())) {
            parseParameter(decl.type(), lineTokens, i + 1, depth, inlineStates, linePos);
        } else if (first.is(MocTokenType.RAW_VALUE) && lastAppendedNode instanceof MocParameterNode paramNode) {
            // Continuation line of a multi-line value
            appendMultilineContinuation(paramNode, first.text(), false);
        }
    }

    private void parseSchemaHeader(List<MocToken> line, int idx) {
        if (idx >= line.size()) return;
        String  text     = line.get(idx).text();
        int     colonIdx = text.lastIndexOf(':');
        String  numStr   = (colonIdx >= 0 ? text.substring(colonIdx + 1) : text).trim();
        Integer parsed   = MouseNumbers.tryParseInt(numStr);
        if (parsed != null && parsed >= 1) {
            document.setSchemaVersion(parsed);
        }
    }

    private void parseLanguageHeader(List<MocToken> line, int idx) {
        if (idx >= line.size()) return;
        String text     = line.get(idx).text();
        int    colonIdx = text.lastIndexOf(':');
        String langPart = (colonIdx >= 0 ? text.substring(colonIdx + 1) : text).trim();
        // If it is written as "en_us (English)", extract the code before the parenthesis
        int parenIdx = langPart.indexOf('(');
        if (parenIdx > 0) langPart = langPart.substring(0, parenIdx).trim();
        if (!langPart.isEmpty()) {
            document.setLanguageCode(langPart);
        }
    }

    private void parseSectionDeclaration(List<MocToken> line, int idx, int depth, Set<ConfigState> inlineStates, SourcePosition pos) {
        String name = idx < line.size() && line.get(idx).is(MocTokenType.IDENTIFIER)
                ? line.get(idx).text() : "";
        if (name.isEmpty()) {
            logWarn("Section name is empty at {0}", pos);
            return;
        }

        MocMetadata    meta    = consumePendingMetadata(inlineStates);
        MocSectionNode section = new MocSectionNode(name, depth, meta, pos);

        if (depth == 0) {
            document.addChild(section);
        } else {
            MocSectionNode parent = findParentSection(depth - 1);
            if (parent != null) parent.addChild(section);
            else document.addChild(section);
        }

        sectionDepthMap.put(depth, section);
        cleanDeeperSections(depth);
        groupStack.clear();
        lastAppendedNode = section;
    }

    private void parseSectionDisabler(List<MocToken> line, int idx, int depth, Set<ConfigState> inlineStates, SourcePosition pos) {
        String name   = idx < line.size() && line.get(idx).is(MocTokenType.IDENTIFIER) ? line.get(idx).text() : "";
        String rawVal = findRawValueInLine(line, idx);

        MocMetadata     meta     = consumePendingMetadata(inlineStates);
        MocDisablerNode disabler = new MocDisablerNode(name, rawVal, false, depth, meta, pos);

        MocSectionNode parent = findParentSection(depth > 0 ? depth - 1 : 0);
        if (parent != null) parent.setDisabler(disabler);
        else logWarn("Orphaned section disabler '{0}' at {1}", name, pos);

        lastAppendedNode = disabler;
    }

    private void parseGroupDeclaration(List<MocToken> line, int idx, int depth, Set<ConfigState> inlineStates, SourcePosition pos) {
        String       name  = idx < line.size() && line.get(idx).is(MocTokenType.IDENTIFIER) ? line.get(idx).text() : "";
        MocMetadata  meta  = consumePendingMetadata(inlineStates);
        MocGroupNode group = new MocGroupNode(name, depth, meta, pos);

        MocSectionNode parentSection = depth > 0 ? findParentSection(depth - 1) : null;

        if (parentSection != null) parentSection.addChild(group);
        else document.addChild(group);

        // Groups cannot be nested; recover cleanly if previous group missed '⟫'
        groupStack.clear();
        groupStack.push(group);
        lastAppendedNode = group;
    }

    private void parseGroupDisabler(List<MocToken> line, int idx, int depth, Set<ConfigState> inlineStates, SourcePosition pos) {
        String name   = idx < line.size() && line.get(idx).is(MocTokenType.IDENTIFIER) ? line.get(idx).text() : "";
        String rawVal = findRawValueInLine(line, idx);

        MocMetadata     meta     = consumePendingMetadata(inlineStates);
        MocDisablerNode disabler = new MocDisablerNode(name, rawVal, true, depth, meta, pos);

        if (!groupStack.isEmpty()) groupStack.peek().setDisabler(disabler);
        else logWarn("Group disabler '{0}' found outside of active group at {1}", name, pos);

        lastAppendedNode = disabler;
    }

    private void parseParameter(
            MocTokenType kindToken, List<MocToken> line, int idx, int depth,
            Set<ConfigState> inlineStates, SourcePosition pos
    ) {
        String           name      = idx < line.size() && line.get(idx).is(MocTokenType.IDENTIFIER) ? line.get(idx).text() : "";
        String           rawVal    = findRawValueInLine(line, idx);
        MocContainerKind container = detectContainerKind(rawVal);

        MocMetadata      meta = consumePendingMetadata(inlineStates);
        MocParameterKind kind = MocParameterKind.fromToken(kindToken);

        MocParameterNode param = new MocParameterNode(name, rawVal, kind, container, depth, meta, pos);

        if (kind.isSubParameter() && !groupStack.isEmpty()) {
            groupStack.peek().addChild(param);
        } else {
            MocSectionNode parentSection = depth > 0 ? findParentSection(depth - 1) : null;

            if (parentSection != null) parentSection.addChild(param);
            else document.addChild(param);
        }

        lastAppendedNode = param;
    }

    private String findRawValueInLine(List<MocToken> line, int startIdx) {
        for (int i = startIdx; i < line.size(); i++) {
            if (line.get(i).is(MocTokenType.RAW_VALUE)) {
                return line.get(i).text();
            }
        }
        return "";
    }

    private MocContainerKind detectContainerKind(String rawVal) {
        if (rawVal.startsWith("◫")) return MocContainerKind.MAP;
        if (rawVal.startsWith("▦")) return MocContainerKind.TABLE;
        if (rawVal.startsWith("⧉")) return MocContainerKind.TUPLE;
        if (rawVal.startsWith("⅀")) return MocContainerKind.EXPRESSION;
        if (rawVal.startsWith("#")) return MocContainerKind.TAG;
        return MocContainerKind.NONE;
    }

    private void appendMultilineContinuation(MocParameterNode param, String extraLine, boolean allowEmpty) {
        if (!allowEmpty && extraLine.isEmpty()) return;
        String combined = param.rawValue().isEmpty() && !allowEmpty ? extraLine : param.rawValue() + "\n" + extraLine;

        MocParameterNode updated = new MocParameterNode(
                param.name(), combined, param.kind(),
                param.containerKind(), param.depth(), param.metadata(), param.position()
        );

        if (param.kind().isSubParameter() && !groupStack.isEmpty()) {
            groupStack.peek().replaceLastChild(updated);
        } else {
            MocSectionNode sect = param.depth() > 0 ? findParentSection(param.depth() - 1) : null;
            if (sect != null) sect.replaceLastChild(updated);
        }
        lastAppendedNode = updated;
    }

    private void parseCommentOrMetadata(List<MocToken> line, int idx, SourcePosition pos) {
        if (idx >= line.size()) return;
        String commentText = line.get(idx).text().trim();
        if (commentText.isEmpty()) return;

        pendingMetadata.addComment(commentText);

        if (commentText.contains("⛔") || commentText.contains("⚠")) {
            parseConstraintMetadata(commentText, pos);
            return;
        }

        if (commentText.contains("❄")) pendingMetadata.addState(ConfigState.FROZEN);
        if (commentText.contains("\uD83D\uDD25")) pendingMetadata.addState(ConfigState.NEW);
        if (commentText.contains("☁")) pendingMetadata.addState(ConfigState.DEPRECATED);
        if (commentText.contains("\uD83D\uDCA4")) pendingMetadata.addState(ConfigState.UNUSED);
        if (commentText.contains("⚡")) pendingMetadata.addState(ConfigState.EXPERIMENTAL);

        int colonIdx = commentText.indexOf(':');
        if (colonIdx > 0) {
            String key = commentText.substring(0, colonIdx).trim().toLowerCase(Locale.ROOT);
            String val = commentText.substring(colonIdx + 1).trim();

            if (key.contains("type") || key.contains("тип")) {
                pendingMetadata.setDeclaredType(val);
            } else if (key.contains("range") || key.contains("диапазон")) {
                pendingMetadata.setDeclaredRange(val);
            } else if (key.contains("default") || key.contains("по-умолчанию")) {
                pendingMetadata.setDeclaredDefault(val);
            } else if (key.contains("rules") || key.contains("правила")) {
                pendingMetadata.setDeclaredRules(val);
            } else if (key.contains("side") || key.contains("сторона")) {
                pendingMetadata.setDeclaredSide(resolveSide(val));
            }
        }
    }

    private void parseConstraintMetadata(String text, SourcePosition pos) {
        String[] parts = text.split(",");
        for (String part : parts) {
            String         clean = part.trim();
            ConstraintType type  = clean.contains("⛔") ? ConstraintType.DISABLED : ConstraintType.RELATION;
            clean = clean.replace("⛔", "").replace("⚠", "").replace("︙", "").trim();

            ConstraintConditionType cond = ConstraintConditionType.EQUAL;
            String                  op   = "=";
            if (clean.contains("≤")) {
                cond = ConstraintConditionType.LESS_OR_EQUAL;
                op = "≤";
            } else if (clean.contains("≥")) {
                cond = ConstraintConditionType.MORE_OR_EQUAL;
                op = "≥";
            } else if (clean.contains("≠")) {
                cond = ConstraintConditionType.NOT_EQUAL;
                op = "≠";
            } else if (clean.contains("<")) {
                cond = ConstraintConditionType.LESS;
                op = "<";
            } else if (clean.contains(">")) {
                cond = ConstraintConditionType.MORE;
                op = ">";
            }

            String[] expr = clean.split(java.util.regex.Pattern.quote(op), 2);
            if (expr.length == 2) {
                String targetPath = expr[0].trim();
                String targetVal  = expr[1].trim();
                if (targetVal.equalsIgnoreCase("Disabled") || targetVal.equalsIgnoreCase("Отключено")) {
                    cond = ConstraintConditionType.DISABLED;
                }
                pendingMetadata.addConstraint(new MocConstraintNode(type, cond, targetPath, targetVal, pos));
            }
        }
    }

    private MocMetadata consumePendingMetadata(Set<ConfigState> inlineStates) {
        MocMetadata meta = pendingMetadata;
        pendingMetadata = new MocMetadata();
        for (ConfigState st : inlineStates) meta.addState(st);
        return meta;
    }

    @Nullable
    private MocSectionNode findParentSection(int depth) {
        for (int d = depth; d >= 0; d--) {
            MocSectionNode s = sectionDepthMap.get(d);
            if (s != null) return s;
        }
        return null;
    }

    private void closeSectionAtDepth(int depth) {
        MocSectionNode sec = sectionDepthMap.get(depth);
        if (sec != null) sec.setClosed(true);
        sectionDepthMap.keySet().removeIf(d -> d >= depth);
    }

    private void cleanDeeperSections(int currentDepth) {
        sectionDepthMap.keySet().removeIf(d -> d > currentDepth);
    }

    private boolean isParameterStartToken(MocTokenType t) {
        return t == MocTokenType.PAR_START || t == MocTokenType.PAR_CONDITION || t == MocTokenType.PAR_LIST
                || t == MocTokenType.PAR_SUB_START || t == MocTokenType.PAR_SUB_CONDITION || t == MocTokenType.PAR_SUB_LIST;
    }

    private boolean isStateBadge(MocTokenType t) {
        return t == MocTokenType.STATE_FROZEN || t == MocTokenType.STATE_NEW
                || t == MocTokenType.STATE_DEPRECATED || t == MocTokenType.STATE_UNUSED
                || t == MocTokenType.STATE_EXPERIMENTAL;
    }

    private ConfigState resolveStateFromBadge(MocTokenType t) {
        return switch (t) {
            case STATE_FROZEN -> ConfigState.FROZEN;
            case STATE_NEW -> ConfigState.NEW;
            case STATE_DEPRECATED -> ConfigState.DEPRECATED;
            case STATE_UNUSED -> ConfigState.UNUSED;
            case STATE_EXPERIMENTAL -> ConfigState.EXPERIMENTAL;
            default -> ConfigState.NEW;
        };
    }

    @Nullable
    private ConfigSide resolveSide(String val) {
        String s = val.toLowerCase(Locale.ROOT);
        if (s.contains("client") || s.contains("клиент")) return ConfigSide.CLIENT;
        if (s.contains("server") || s.contains("сервер")) return ConfigSide.SERVER;
        if (s.contains("synced") || s.contains("синхрон")) return ConfigSide.SYNCED;
        if (s.contains("common") || s.contains("общ")) return ConfigSide.COMMON;
        return null;
    }

    private boolean isAtEnd() { return cursor >= tokens.size() || tokens.get(cursor).is(MocTokenType.EOF); }
    private MocToken peek()   { return tokens.get(cursor); }
    private MocToken advance() {
        if (!isAtEnd()) cursor++;
        return tokens.get(cursor - 1);
    }

    private void logWarn(String message, Object... args) {
        if (logger != null) {
            logger.atWarn().withPrefix(LogPrefixes.CONFIG).withStyle(ConsoleColor.YELLOW_BG).log(message, args);
        }
    }
}