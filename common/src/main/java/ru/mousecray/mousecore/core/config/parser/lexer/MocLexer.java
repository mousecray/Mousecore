/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.core.config.parser.lexer;

import ru.mousecray.mousecore.api.anno.MethodReturnsNonnullByDefault;
import ru.mousecray.mousecore.api.utils.MouseStrings;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@ParametersAreNonnullByDefault
@MethodReturnsNonnullByDefault
public final class MocLexer {
    private final String source;
    private final int    length;

    private int cursor = 0;
    private int line   = 1;
    private int column = 1;

    private static final List<MocTokenType> BADGE_TOKENS = List.of(
            MocTokenType.STATE_NEW,
            MocTokenType.STATE_UNUSED,
            MocTokenType.STATE_FROZEN,
            MocTokenType.STATE_DEPRECATED,
            MocTokenType.STATE_EXPERIMENTAL
    );

    private static final List<MocTokenType> DECL_TOKENS = List.of(
            MocTokenType.SECTION_START,
            MocTokenType.SECTION_DISABLER,
            MocTokenType.GROUP_START,
            MocTokenType.GROUP_DISABLER,
            MocTokenType.PAR_START,
            MocTokenType.PAR_CONDITION,
            MocTokenType.PAR_LIST,
            MocTokenType.PAR_SUB_START,
            MocTokenType.PAR_SUB_CONDITION,
            MocTokenType.PAR_SUB_LIST
    );

    public MocLexer(String source) {
        this.source = Objects.requireNonNull(source);
        length = source.length();
    }

    public List<MocToken> tokenize() {
        List<MocToken> tokens = new ArrayList<>();

        while (!isAtEnd()) tokenizeLine(tokens);

        tokens.add(new MocToken(MocTokenType.EOF, "", currentPosition()));
        return tokens;
    }

    private void tokenizeLine(List<MocToken> out) {
        skipInlineWhitespace();
        if (isAtEnd()) return;

        if (consumeNewlineIfPresent(out)) return;

        // 1. Indents '│'
        boolean hasBorder = false;
        while (!isAtEnd() && match(MocTokenType.SECTION_BORDER.getSymbol())) {
            hasBorder = true;
            out.add(new MocToken(MocTokenType.SECTION_BORDER, MocTokenType.SECTION_BORDER.getSymbol(),
                    new SourcePosition(line, column - 1)));
            skipInlineWhitespace();
        }

        if (isAtEnd() || consumeNewlineIfPresent(out)) return;

        SourcePosition pos = currentPosition();

        // 2. File headers (⚑, 🌏️, 🌏)
        if (match(MocTokenType.HEADER_SCHEMA.getSymbol())) {
            out.add(new MocToken(MocTokenType.HEADER_SCHEMA, MocTokenType.HEADER_SCHEMA.getSymbol(), pos));
            emitRestOfLineAsRaw(out);
            consumeNewlineIfPresent(out);
            return;
        }
        if (match(MocTokenType.HEADER_LANG.getSymbol())) {
            if (!isAtEnd() && peek() == (char) 0xFE0F) advance();
            out.add(new MocToken(MocTokenType.HEADER_LANG, MocTokenType.HEADER_LANG.getSymbol(), pos));
            emitRestOfLineAsRaw(out);
            consumeNewlineIfPresent(out);
            return;
        }

        // 3. Section close '└' or group close '⟫'
        if (match(MocTokenType.SECTION_CORNER.getSymbol())) {
            out.add(new MocToken(MocTokenType.SECTION_CORNER, MocTokenType.SECTION_CORNER.getSymbol(), pos));
            skipRestOfLine();
            consumeNewlineIfPresent(out);
            return;
        }
        if (match(MocTokenType.GROUP_CLOSE.getSymbol())) {
            out.add(new MocToken(MocTokenType.GROUP_CLOSE, MocTokenType.GROUP_CLOSE.getSymbol(), pos));
            skipRestOfLine();
            consumeNewlineIfPresent(out);
            return;
        }

        // 4. Comment / metadata '︙'
        if (match(MocTokenType.COMMENT_PREFIX.getSymbol())) {
            out.add(new MocToken(MocTokenType.COMMENT_PREFIX, MocTokenType.COMMENT_PREFIX.getSymbol(), pos));
            emitRestOfLineAsRaw(out);
            consumeNewlineIfPresent(out);
            return;
        }

        // 5. Optional state badges before the icon (e.g.: 🔥 ⚡ ● Param)
        boolean matchedBadge;
        do {
            matchedBadge = false;
            skipInlineWhitespace();
            SourcePosition bPos = currentPosition();
            for (MocTokenType badge : BADGE_TOKENS) {
                if (match(badge.getSymbol())) {
                    out.add(new MocToken(badge, badge.getSymbol(), bPos));
                    matchedBadge = true;
                    break;
                }
            }
        } while (matchedBadge);

        skipInlineWhitespace();
        if (isAtEnd() || consumeNewlineIfPresent(out)) return;

        // 6. Check whether there is a section / group / parameter declaration icon
        MocTokenType   declType = null;
        SourcePosition declPos  = currentPosition();
        for (MocTokenType dt : DECL_TOKENS) {
            if (match(dt.getSymbol())) {
                declType = dt;
                break;
            }
        }

        if (declType != null) {
            out.add(new MocToken(declType, declType.getSymbol(), declPos));
            if (declType == MocTokenType.SECTION_START) tokenizeSectionHeaderRest(out);
            else tokenizeArrowHeaderRest(out);
            consumeNewlineIfPresent(out);
            return;
        }

        // 7. Decorative header divider (───...) is ignored only at root level (header)
        if (!hasBorder && (peek() == '─' || peek() == '═')) {
            skipRestOfLine();
            consumeNewlineIfPresent(out);
            return;
        }

        // 8. Continuation line of a multi-line value (list, map, table, matrix, NBT)
        emitRestOfLineAsRaw(out);
        consumeNewlineIfPresent(out);
    }

    private void tokenizeSectionHeaderRest(List<MocToken> out) {
        skipInlineWhitespace();
        SourcePosition namePos = currentPosition();
        String         rest    = readRestOfLineRaw();

        // The section ends with ':' (e.g. "■ My Section:")
        int lastColon = rest.lastIndexOf(':');
        if (lastColon >= 0) {
            String name = trim(rest.substring(0, lastColon));
            out.add(new MocToken(MocTokenType.IDENTIFIER, name, namePos));
            out.add(new MocToken(MocTokenType.COLON, ":", new SourcePosition(line, namePos.column() + lastColon)));
        } else {
            // Error recovery: the user forgot the colon
            out.add(new MocToken(MocTokenType.IDENTIFIER, trim(rest), namePos));
        }
    }

    private void tokenizeArrowHeaderRest(List<MocToken> out) {
        skipInlineWhitespace();
        SourcePosition namePos = currentPosition();
        String         rest    = readRestOfLineRaw();

        String arrow    = MocTokenType.ARROW.getSymbol();
        int    arrowIdx = rest.indexOf(arrow);
        if (arrowIdx >= 0) {
            String name    = trim(rest.substring(0, arrowIdx));
            String valPart = trim(rest.substring(arrowIdx + arrow.length()));

            out.add(new MocToken(MocTokenType.IDENTIFIER, name, namePos));
            out.add(new MocToken(MocTokenType.ARROW, arrow, new SourcePosition(line, namePos.column() + arrowIdx)));

            if (valPart.equals(MocTokenType.GROUP_OPEN.getSymbol())) {
                out.add(new MocToken(MocTokenType.GROUP_OPEN, MocTokenType.GROUP_OPEN.getSymbol(),
                        new SourcePosition(line, namePos.column() + arrowIdx + arrow.length())));
            } else if (!valPart.isEmpty()) {
                out.add(new MocToken(MocTokenType.RAW_VALUE, valPart,
                        new SourcePosition(line, namePos.column() + arrowIdx + arrow.length())));
            }
        } else {
            // Support for the user's fallback "->" separator
            int asciiArrowIdx = rest.indexOf("->");
            if (asciiArrowIdx >= 0) {
                String name    = trim(rest.substring(0, asciiArrowIdx));
                String valPart = trim(rest.substring(asciiArrowIdx + 2));
                out.add(new MocToken(MocTokenType.IDENTIFIER, name, namePos));
                out.add(new MocToken(MocTokenType.ARROW, "->", new SourcePosition(line, namePos.column() + asciiArrowIdx)));
                if (valPart.equals(MocTokenType.GROUP_OPEN.getSymbol())) {
                    out.add(new MocToken(MocTokenType.GROUP_OPEN, MocTokenType.GROUP_OPEN.getSymbol(),
                            new SourcePosition(line, namePos.column() + asciiArrowIdx + 2)));
                } else if (!valPart.isEmpty()) {
                    out.add(new MocToken(MocTokenType.RAW_VALUE, valPart,
                            new SourcePosition(line, namePos.column() + asciiArrowIdx + 2)));
                }
            } else {
                out.add(new MocToken(MocTokenType.IDENTIFIER, trim(rest), namePos));
            }
        }
    }

    private void emitRestOfLineAsRaw(List<MocToken> out) {
        skipInlineWhitespace();
        SourcePosition pos = currentPosition();
        String         raw = trim(readRestOfLineRaw());
        if (!raw.isEmpty()) {
            out.add(new MocToken(MocTokenType.RAW_VALUE, raw, pos));
        }
    }

    private String readRestOfLineRaw() {
        int start = cursor;
        while (!isAtEnd()) {
            char c = peek();
            if (c == '\n' || c == '\r') break;
            advance();
        }
        return source.substring(start, cursor);
    }

    private void skipRestOfLine() {
        while (!isAtEnd()) {
            char c = peek();
            if (c == '\n' || c == '\r') break;
            advance();
        }
    }

    private boolean consumeNewlineIfPresent(List<MocToken> out) {
        if (isAtEnd()) return false;
        SourcePosition pos = currentPosition();
        if (peek() == '\n') {
            advance();
            out.add(new MocToken(MocTokenType.NEWLINE, "\n", pos));
            newLine();
            return true;
        }
        if (peek() == '\r') {
            advance();
            if (!isAtEnd() && peek() == '\n') advance();
            out.add(new MocToken(MocTokenType.NEWLINE, "\n", pos));
            newLine();
            return true;
        }
        return false;
    }

    private void skipInlineWhitespace() {
        while (!isAtEnd()) {
            char c = peek();
            if (c == ' ' || c == '\t') advance();
            else break;
        }
    }

    private boolean match(String expected) {
        if (cursor + expected.length() > length) return false;
        if (!source.startsWith(expected, cursor)) return false;
        for (int i = 0; i < expected.length(); i++) advance();
        return true;
    }

    private char peek() {
        return source.charAt(cursor);
    }

    private void advance() {
        if (!isAtEnd()) {
            cursor++;
            column++;
        }
    }

    private void newLine() {
        line++;
        column = 1;
    }

    private boolean isAtEnd() {
        return cursor >= length;
    }

    private SourcePosition currentPosition() {
        return new SourcePosition(line, column);
    }

    private static String trim(String s) {
        String t = MouseStrings.trimWith(s, true, '\t');
        return t == null ? "" : t;
    }
}