/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.core.config.parser;

import com.google.common.collect.ImmutableList;
import org.apache.commons.lang3.StringUtils;
import ru.mousecray.mousecore.api.config.sect.ConfigSectBase;
import ru.mousecray.mousecore.api.config.utils.*;
import ru.mousecray.mousecore.api.config.val.ConfigVal;
import ru.mousecray.mousecore.api.config.val.base.ConfigValSimpleList;
import ru.mousecray.mousecore.api.config.val.container.list.ConfigValSimpleListNumber;
import ru.mousecray.mousecore.api.config.val.container.list.ConfigValSimpleListVector3;
import ru.mousecray.mousecore.api.container.ImmutableDisplayNameMap;
import ru.mousecray.mousecore.api.customtype.CustomType;
import ru.mousecray.mousecore.api.customtype.range.Range;
import ru.mousecray.mousecore.api.customtype.range.RangeContainer;
import ru.mousecray.mousecore.api.customtype.type.IValType;
import ru.mousecray.mousecore.api.customtype.type.ValType;
import ru.mousecray.mousecore.api.customtype.values.logic.PlusMinusType;
import ru.mousecray.mousecore.api.log.ConsoleColor;
import ru.mousecray.mousecore.api.log.LogPrefixes;
import ru.mousecray.mousecore.api.log.MouseLogger;
import ru.mousecray.mousecore.api.utils.MouseNumbers;
import ru.mousecray.mousecore.api.utils.MouseStrings;
import ru.mousecray.mousecore.core.config.MouseConfigImpl;
import ru.mousecray.mousecore.core.config.io.IOResultImpl;
import ru.mousecray.mousecore.core.config.par.ConfigParBaseImpl;
import ru.mousecray.mousecore.core.config.par.ConfigParDisablerImpl;
import ru.mousecray.mousecore.core.config.par.ConfigParImpl;
import ru.mousecray.mousecore.core.config.par.group.ConfigParGroupImpl;
import ru.mousecray.mousecore.core.config.parser.ast.MocDocumentNode;
import ru.mousecray.mousecore.core.config.sect.ConfigSectImpl;
import ru.mousecray.mousecore.core.config.val.ConfigValImpl;
import ru.mousecray.mousecore.core.config.val.base.ConfigValNumberImpl;
import ru.mousecray.mousecore.core.config.val.base.ConfigValVector3Impl;
import ru.mousecray.mousecore.core.config.val.number.ConfigValRangeImpl;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.nio.file.attribute.FileTime;
import java.util.*;
import java.util.stream.Collectors;

public final class ConfigParser {
    public static final String EXTENSION = ".moc";

    public static final String
            headerSchema      = "⚑", headerLang = "🌏️", headerDivider = "────────────────────────────────────────────────────────────────────────────────",
            sectionStart      = "■", sectionDisabler = "▢", groupStart = "◉", groupDisabler = "◎", groupOpen = "⟪", groupClose = "⟫",
            parStart          = "●", parConditionStart = "◆", parListStart = "▶", parSubStart = "○", parSubConditionStart = "◇",
            parSubListStart   = "▷", parEqual = "→", sectionEqual = ":",
            sectionBorder     = "│", sectionCorner = "└", comment = "︙", delimiter = "\t", empty = "",
            constrDisabled    = "⛔", constrRelation = "⚠", constrEqual = "=", constrLess = "<", constrMore = ">",
            constrLessOrEqual = "≤", constrMoreOrEqual = "≥", constrNotEqual = "≠",
            mapStart          = "◫", mapOpen = "⸨", mapClose = "⸩", mapArrow = "⋙",
            tableStart        = "▦", tableOpen = "【", tableClose = "】", rowOpen = "⟦", rowClose = "⟧", columnSep = "∥",
            tupleStart        = "⧉", exprStart = "⅀", tagStart = "#",
            stateFrozen       = "❄", stateNew = "\uD83D\uDD25", stateDeprecated = "☁", stateUnused = "\uD83D\uDCA4", stateExperimental = "⚡";

    private final           MouseConfigImpl config;
    @Nullable private final MouseLogger     logger;
    private final           File            parentDir, file, tempFile;
    public FileTime lastModTime;

    public ConfigParser(@Nonnull MouseConfigImpl config, @Nullable MouseLogger logger) {
        this.config = Objects.requireNonNull(config);
        parentDir = config.getPath();
        file = new File(parentDir, config.getName() + EXTENSION);
        tempFile = new File(parentDir, config.getName() + EXTENSION + "~");
        this.logger = logger;
    }

    public IOResultImpl readFile() {
        if (!parentDir.exists() || !file.exists()) {
            if (logger != null) {
                logger.atInfo()
                        .withPrefix(LogPrefixes.CONFIG)
                        .withStyle(ConsoleColor.YELLOW_BG)
                        .log("Config file '{0}' is not found. It will be created on save", file.getAbsolutePath());
            }
            return IOResultImpl.createNotFound();
        } else {
            if (logger != null) {
                logger.atInfo()
                        .withPrefix(LogPrefixes.CONFIG)
                        .withStyle(ConsoleColor.GREEN_BG)
                        .log("Config file '{0}' is found. Reading via AST Parser", file.getAbsolutePath());
            }
            return internalReadFile();
        }
    }

    private IOResultImpl internalReadFile() {
        try {
            String          content  = Files.readString(file.toPath(), StandardCharsets.UTF_8);
            MocParser       parser   = new MocParser(content, logger);
            MocDocumentNode document = parser.parseDocument();
            return MocModelBinder.bind(document, config, file, logger);
        } catch (IOException e) {
            return IOResultImpl.createError(e);
        } finally {
            try {
                lastModTime = Files.getLastModifiedTime(file.toPath());
            } catch (IOException e) {
                if (logger != null) {
                    logger.atDebug().log("Failed to update last modified time: {0}", e.getMessage());
                }
            }
        }
    }

    @SuppressWarnings({ "ResultOfMethodCallIgnored", "DataFlowIssue", "unchecked", "rawtypes", "RedundantSuppression" })
    public IOResultImpl writeFile() {
        if (!parentDir.exists()) parentDir.mkdirs();

        try {
            try (BufferedWriter fileWriter = Files.newBufferedWriter(
                    tempFile.toPath(), StandardCharsets.UTF_8,
                    StandardOpenOption.TRUNCATE_EXISTING,
                    StandardOpenOption.CREATE)
            ) {
                ConfigDictionary dictionary = config.getDictionary();

                // === Document header (Schema version ⚑ and Language 🌏️) ===
                fileWriter.write(MouseStrings.format("{0} {1}{2} {3}",
                        headerSchema, dictionary.getLocaleForLocale(ConfigLocaleType.SCHEMA_VERSION),
                        sectionEqual, config.getSchemaVersion()));
                fileWriter.newLine();
                fileWriter.write(MouseStrings.format("{0} {1}",
                        headerLang, config.getLanguage().getMinecraftCode()));
                fileWriter.newLine();
                fileWriter.write(headerDivider);
                fileWriter.newLine();
                fileWriter.newLine();

                config.write(
                        section -> {
                            try {
                                if (section instanceof ConfigSectImpl fullSect) {
                                    int    deep        = fullSect.getDeep();
                                    String bordersOnly = StringUtils.repeat(sectionBorder, delimiter, deep);
                                    String bordersTab  = bordersOnly + (deep > 0 ? delimiter : empty);

                                    // 1. Section comment
                                    if (fullSect.getComment() != null) {
                                        writeCommentLines(fileWriter, bordersTab, fullSect.getComment());
                                    }

                                    // 2. Explicitly specified Side and States of the section
                                    writeSideAndStatesMetadata(fileWriter, bordersTab, fullSect.hasExplicitSide() ? fullSect.getSide() : null,
                                            fullSect.getStates(), dictionary);

                                    // 3. Section header: [Badges] ■ Name:
                                    String badges = formatStateBadges(fullSect.getStates());
                                    fileWriter.write(MouseStrings.format("{0}{1}{2} {3}{4}",
                                            bordersTab, badges, sectionStart,
                                            section.getName().getDisplayName(), sectionEqual));
                                    fileWriter.newLine();

                                    // 4. Section disabler
                                    if (fullSect.canBeDisabled() && fullSect.disablePar != null) {
                                        writeDisabler(fileWriter, bordersTab + sectionBorder + delimiter, sectionDisabler,
                                                fullSect.disablePar, dictionary);
                                    }

                                    fileWriter.write(bordersOnly + (deep > 0 ? delimiter : empty) + sectionBorder);
                                    fileWriter.newLine();

                                } else if (section instanceof ConfigParBaseImpl<?> par) {
                                    int    deep        = par.getDeep();
                                    String bordersOnly = StringUtils.repeat(sectionBorder, delimiter, deep);
                                    String bordersTab  = bordersOnly + (deep > 0 ? delimiter : empty);

                                    boolean hasComment = par.getComment() != null;
                                    if (hasComment) {
                                        writeCommentLines(fileWriter, bordersTab, par.getComment());
                                    }

                                    if (section instanceof ConfigParImpl<?> parImpl) {
                                        ConfigValImpl configVal = parImpl.getConfigVal();

                                        // Explicit Side and States of the parameter
                                        boolean wroteMeta = writeSideAndStatesMetadata(fileWriter, bordersTab,
                                                parImpl.hasExplicitSide() ? parImpl.getSide() : null,
                                                configVal.getStates(), dictionary);

                                        // Full documentation header of the parameter
                                        writeValueMetadata(fileWriter, bordersTab, !hasComment && !wroteMeta, configVal, dictionary);

                                        // Value line: [Badges] ●/◆/▶ Name → [Formatted value]
                                        IValType type = configVal.getType();
                                        String parIcon = type == ValType.SIMPLE_LIST ? parListStart
                                                : type == ValType.SIMPLE_CONDITION ? parConditionStart : parStart;
                                        String badges = formatStateBadges(configVal.getStates());

                                        writeFormattedValueLines(
                                                fileWriter, bordersTab, bordersTab + sectionBorder + delimiter,
                                                badges + parIcon + " " + par.getName().getDisplayName() + " " + parEqual + " ",
                                                configVal
                                        );

                                    } else if (section instanceof ConfigParGroupImpl<?> parGroup) {
                                        // Explicit Side and States of the group itself
                                        writeSideAndStatesMetadata(fileWriter, bordersTab,
                                                parGroup.hasExplicitSide() ? parGroup.getSide() : null,
                                                parGroup.getStates(), dictionary);

                                        // Group header: [Badges] ◉ Name → ⟪
                                        String groupBadges = formatStateBadges(parGroup.getStates());
                                        fileWriter.write(MouseStrings.format("{0}{1}{2} {3} {4} {5}",
                                                bordersTab, groupBadges, groupStart,
                                                par.getName().getDisplayName(), parEqual, groupOpen));
                                        fileWriter.newLine();

                                        String groupContentTab = bordersTab + delimiter;

                                        // Group disabler
                                        if (parGroup.canBeDisabled() && parGroup.disablePar != null) {
                                            writeDisabler(fileWriter, groupContentTab, groupDisabler,
                                                    parGroup.disablePar, dictionary);
                                            fileWriter.write(groupContentTab);
                                            fileWriter.newLine();
                                        }

                                        // Group sub-parameters (with a full metadata header for each!)
                                        List<ImmutableDisplayNameMap.Entry<ConfigVal<?>>> entries = new ArrayList<>();
                                        for (ImmutableDisplayNameMap.Entry<ConfigVal<?>> entry : parGroup.getValues()) {
                                            entries.add(entry);
                                        }

                                        for (int i = 0; i < entries.size(); i++) {
                                            ImmutableDisplayNameMap.Entry<ConfigVal<?>> entry     = entries.get(i);
                                            ConfigValImpl                               configVal = (ConfigValImpl) entry.value();

                                            writeValueMetadata(fileWriter, groupContentTab, true, configVal, dictionary);

                                            IValType type = configVal.getType();
                                            String subParIcon = type == ValType.SIMPLE_LIST ? parSubListStart
                                                    : type == ValType.SIMPLE_CONDITION ? parSubConditionStart : parSubStart;
                                            String subBadges = formatStateBadges(configVal.getStates());

                                            writeFormattedValueLines(
                                                    fileWriter, groupContentTab, groupContentTab + sectionBorder + delimiter,
                                                    subBadges + subParIcon + " " + entry.key().getDisplayName() + " " + parEqual + " ",
                                                    configVal
                                            );

                                            if (i < entries.size() - 1) {
                                                fileWriter.write(groupContentTab);
                                                fileWriter.newLine();
                                            }
                                        }

                                        // Group closing: ⟫
                                        fileWriter.write(bordersTab + groupClose);
                                        fileWriter.newLine();
                                    }
                                }
                            } catch (IOException e) {
                                if (logger != null) logger.atError().withException(e).log("Failed writing element: {0}", section.getName());
                            }
                        },
                        section -> {
                            try {
                                if (section instanceof ConfigSectImpl) {
                                    int    deep        = section.getDeep();
                                    String bordersOnly = StringUtils.repeat(sectionBorder, delimiter, deep);
                                    String bordersTab  = bordersOnly + (deep > 0 ? delimiter : empty);

                                    fileWriter.write(bordersTab + sectionCorner);
                                    fileWriter.newLine();

                                    if (deep > 0) {
                                        fileWriter.write(bordersOnly);
                                        fileWriter.newLine();
                                    } else if (!section.equals(config.sections.getLast())) {
                                        fileWriter.newLine();
                                    }
                                } else if (section instanceof ConfigParBaseImpl) {
                                    int deep = section.getDeep();
                                    if (deep > 0) {
                                        fileWriter.write(StringUtils.repeat(sectionBorder, delimiter, deep));
                                        fileWriter.newLine();
                                    }
                                }
                            } catch (IOException e) {
                                if (logger != null) logger.atError().withException(e).log("Failed closing element: {0}", section.getName());
                            }
                        }
                );
            }

            Path tempPath   = tempFile.toPath();
            Path targetPath = file.toPath();

            if (Files.exists(tempPath)) {
                try {
                    Files.move(tempPath, targetPath, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
                } catch (AtomicMoveNotSupportedException e) {
                    Files.move(tempPath, targetPath, StandardCopyOption.REPLACE_EXISTING);
                }
            }

            try {
                lastModTime = Files.getLastModifiedTime(targetPath);
            } catch (IOException ignored) { }

            if (logger != null) {
                logger.atInfo()
                        .withPrefix(LogPrefixes.CONFIG)
                        .withStyle(ConsoleColor.GREEN_BG)
                        .log("Config file '{0}' has been saved", file.getAbsolutePath());
            }
            return IOResultImpl.createSuccess();
        } catch (IOException e) {
            if (logger != null) {
                logger.atError()
                        .withException(e)
                        .withPrefix(LogPrefixes.CONFIG)
                        .withStyle(ConsoleColor.RED_BG)
                        .log("Failed to write config file '{0}'", file.getAbsolutePath());
            }
            return IOResultImpl.createError(e);
        }
    }

    // ==================== Methods for formatted block writing ====================

    @SuppressWarnings({ "rawtypes", "unchecked", "DataFlowIssue", "RedundantSuppression" })
    private void writeDisabler(
            BufferedWriter writer, String prefixTab, String icon,
            ConfigParDisablerImpl disablePar, ConfigDictionary dictionary
    ) throws IOException {
        PlusMinusType      def       = disablePar.getValue().getDefaultValue();
        PredefinedValue<?> configure = disablePar.getValue().getCurrConfigureFromValue(def);
        String defString = (configure != null ? configure.getName().getDisplayName() : def.toString())
                .replace("\r\n", " ").replace("\n", " ");

        writer.write(MouseStrings.format("{0}{1} {2}{3} {4}",
                prefixTab, comment,
                dictionary.getLocaleForLocale(disablePar.getValue().getDefaultLocaleType()),
                sectionEqual, defString));
        writer.newLine();

        if (disablePar.getValue().saveConfigureValues()) {
            ImmutableList<PredefinedValue<PlusMinusType>> configureValues = disablePar.getValue().getConfigureValues();
            for (String s : groupPredefinedBaseOnLength(
                    dictionary.getLocaleForLocale(disablePar.getValue().getPredefinedLocaleType()),
                    parEqual, delimiter, configureValues, 120
            )) {
                writer.write(MouseStrings.format("{0}{1} {2}", prefixTab, comment, s));
                writer.newLine();
            }
        }

        if (disablePar.getValue().saveConstraints()) {
            List<? extends Constraint> constraints = disablePar.getValue().getConstraints();
            if (!constraints.isEmpty()) {
                for (String s : groupConstraintsBaseOnLength(
                        config,
                        dictionary.getLocaleForLocale(disablePar.getValue().getConstraintsLocaleType()),
                        parEqual, delimiter,
                        dictionary.getLocaleForLocale(ConfigLocaleType.DISABLED_STATE),
                        constrDisabled, constrRelation,
                        constrEqual, constrLess, constrMore, constrLessOrEqual, constrMoreOrEqual, constrNotEqual,
                        constraints, 120
                )) {
                    writer.write(MouseStrings.format("{0}{1} {2}", prefixTab, comment, s));
                    writer.newLine();
                }
            }
        }

        writer.write(MouseStrings.format("{0}{1} {2} {3} {4}",
                prefixTab, icon,
                disablePar.getName().getDisplayName(), parEqual, disablePar.getValue().value.toString()));
        writer.newLine();
    }

    @SuppressWarnings("DataFlowIssue")
    private static void writeCommentLines(BufferedWriter writer, String prefix, String commentText) throws IOException {
        for (String paragraph : commentText.split("\\r?\\n")) {
            if (paragraph.isEmpty()) {
                writer.write(prefix + comment);
                writer.newLine();
            } else {
                for (String s : MouseStrings.splitWordsBaseOnLength(paragraph, delimiter, 120)) {
                    writer.write(MouseStrings.format("{0}{1} {2}", prefix, comment, s));
                    writer.newLine();
                }
            }
        }
    }

    @SuppressWarnings("DataFlowIssue")
    private boolean writeSideAndStatesMetadata(
            BufferedWriter writer, String bordersTab,
            @Nullable ConfigSide explicitSide, EnumSet<ConfigState> states, ConfigDictionary dictionary
    ) throws IOException {
        boolean wrote = false;
        if (explicitSide != null) {
            String sideName = switch (explicitSide) {
                case CLIENT -> dictionary.getLocaleForLocale(ConfigLocaleType.SIDE_CLIENT);
                case SERVER -> dictionary.getLocaleForLocale(ConfigLocaleType.SIDE_SERVER);
                case SYNCED -> dictionary.getLocaleForLocale(ConfigLocaleType.SIDE_SYNCED);
                case COMMON -> dictionary.getLocaleForLocale(ConfigLocaleType.SIDE_COMMON);
            };
            writer.write(MouseStrings.format("{0}{1} {2}{3} {4}",
                    bordersTab, comment, dictionary.getLocaleForLocale(ConfigLocaleType.SIDE), sectionEqual, sideName));
            writer.newLine();
            wrote = true;
        }
        if (!states.isEmpty()) {
            List<String> stateParts = new ArrayList<>();
            if (states.contains(ConfigState.NEW)) stateParts.add(stateNew + " " + dictionary.getLocaleForLocale(ConfigLocaleType.STATE_NEW));
            if (states.contains(ConfigState.FROZEN)) stateParts.add(stateFrozen + " " + dictionary.getLocaleForLocale(ConfigLocaleType.STATE_FROZEN));
            if (states.contains(ConfigState.EXPERIMENTAL))
                stateParts.add(stateExperimental + " " + dictionary.getLocaleForLocale(ConfigLocaleType.STATE_EXPERIMENTAL));
            if (states.contains(ConfigState.DEPRECATED))
                stateParts.add(stateDeprecated + " " + dictionary.getLocaleForLocale(ConfigLocaleType.STATE_DEPRECATED));
            if (states.contains(ConfigState.UNUSED)) stateParts.add(stateUnused + " " + dictionary.getLocaleForLocale(ConfigLocaleType.STATE_UNUSED));

            writer.write(MouseStrings.format("{0}{1} {2}{3} {4}",
                    bordersTab, comment, dictionary.getLocaleForLocale(ConfigLocaleType.STATE),
                    sectionEqual, String.join(", ", stateParts)));
            writer.newLine();
            wrote = true;
        }
        return wrote;
    }

    @SuppressWarnings({ "rawtypes", "unchecked", "DataFlowIssue", "RedundantSuppression" })
    private void writeValueMetadata(
            BufferedWriter writer, String bordersTab, boolean startFreshIndent,
            ConfigValImpl configVal, ConfigDictionary dictionary
    ) throws IOException {
        boolean hasSecondGroup = false;

        // 1. Type
        if (configVal.saveType()) {
            if (!startFreshIndent) {
                writer.write(bordersTab + comment);
                writer.newLine();
            }
            IValType type = configVal.getType();
            String specificDataType = type == ValType.SIMPLE_LIST
                    ? dictionary.getLocaleForType(((ConfigValSimpleList<?>) configVal).getListComponentType())
                    : (configVal.getSpecificDataType() != null ? (String) configVal.getSpecificDataType().apply(configVal) : null);

            writer.write(MouseStrings.format("{0}{1} {2}{3} {4}{5}",
                    bordersTab, comment,
                    dictionary.getLocaleForLocale(configVal.getTypeLocaleType()), sectionEqual,
                    dictionary.getLocaleForType(type),
                    specificDataType != null ? " (" + StringUtils.capitalize(specificDataType) + ')' : ""));
            writer.newLine();
            hasSecondGroup = true;
        }

        // 2. Ranges (Number, RangeType Boundary/Span, Vector3 X/Y/Z, ListNumber, ListVector3 X/Y/Z)
        hasSecondGroup |= writeAllRanges(writer, bordersTab, !startFreshIndent && !hasSecondGroup, configVal, dictionary);

        // 3. Default
        if (configVal.saveDefaultValue()) {
            if (!startFreshIndent && !hasSecondGroup) {
                writer.write(bordersTab + comment);
                writer.newLine();
            }
            CustomType<?>      def       = (CustomType<?>) configVal.getDefaultValue();
            PredefinedValue<?> configure = configVal.getCurrConfigureFromValue(def);
            String defString = (configure != null
                    ? configure.getName().getDisplayName()
                    : MouseNumbers.formatObjectIfNumber(def, false, true))
                    .replace("\r\n", " ").replace("\n", " ");

            writer.write(MouseStrings.format("{0}{1} {2}{3} {4}",
                    bordersTab, comment,
                    dictionary.getLocaleForLocale(configVal.getDefaultLocaleType()),
                    sectionEqual, defString));
            writer.newLine();
            hasSecondGroup = true;
        }

        boolean hasThirdGroup = false;

        // 4. Predefined Values
        if (configVal.saveConfigureValues()) {
            List<PredefinedValue> configureValues = configVal.getConfigureValues();
            if (!configureValues.isEmpty()) {
                if (!startFreshIndent || hasSecondGroup) {
                    writer.write(bordersTab + comment);
                    writer.newLine();
                }
                for (String s : groupPredefinedBaseOnLength(
                        dictionary.getLocaleForLocale(configVal.getPredefinedLocaleType()),
                        parEqual, delimiter, configureValues, 120
                )) {
                    writer.write(MouseStrings.format("{0}{1} {2}", bordersTab, comment, s));
                    writer.newLine();
                }
                hasThirdGroup = true;
            }
        }

        // 5. Constraints
        if (configVal.saveConstraints()) {
            List<Constraint<? extends CustomType<?>>> constraints = configVal.getConstraints();
            if (!constraints.isEmpty()) {
                if ((!startFreshIndent || hasSecondGroup) && !hasThirdGroup) {
                    writer.write(bordersTab + comment);
                    writer.newLine();
                }
                for (String s : groupConstraintsBaseOnLength(
                        config,
                        dictionary.getLocaleForLocale(configVal.getConstraintsLocaleType()),
                        parEqual, delimiter,
                        dictionary.getLocaleForLocale(ConfigLocaleType.DISABLED_STATE),
                        constrDisabled, constrRelation,
                        constrEqual, constrLess, constrMore, constrLessOrEqual, constrMoreOrEqual, constrNotEqual,
                        constraints, 120
                )) {
                    writer.write(MouseStrings.format("{0}{1} {2}", bordersTab, comment, s));
                    writer.newLine();
                }
                hasThirdGroup = true;
            }
        }

        // 6. Rules
        if (configVal.saveRules()) {
            String rulesForType = configVal.getRules(dictionary);
            if (rulesForType != null) {
                if ((!startFreshIndent || hasSecondGroup) && !hasThirdGroup) {
                    writer.write(bordersTab + comment);
                    writer.newLine();
                }
                for (String s : MouseStrings.splitWordsBaseOnLength(
                        dictionary.getLocaleForLocale(configVal.getTypeLocaleRules()) + ": " + rulesForType, delimiter, 120
                )) {
                    writer.write(MouseStrings.format("{0}{1} {2}", bordersTab, comment, s));
                    writer.newLine();
                }
            }
        }
    }

    @SuppressWarnings({ "rawtypes", "DataFlowIssue" })
    private boolean writeAllRanges(
            BufferedWriter writer, String bordersTab, boolean needDividerLine,
            ConfigValImpl configVal, ConfigDictionary dictionary
    ) throws IOException {
        String  rangeTitle = dictionary.getLocaleForLocale(ConfigLocaleType.RANGE);
        boolean wrote      = false;

        if (configVal instanceof ConfigValRangeImpl rangeVal) {
            RangeContainer<?> boundary = rangeVal.getBoundaryRange();
            RangeContainer<?> span     = rangeVal.getSpanRange();
            if (!boundary.isEmpty()) {
                if (needDividerLine) {
                    writer.write(bordersTab + comment);
                    writer.newLine();
                    needDividerLine = false;
                }
                for (String s : groupRangesBaseOnLength(rangeTitle + " (Boundary)", parEqual, delimiter, boundary.getRanges(), 120)) {
                    writer.write(MouseStrings.format("{0}{1} {2}", bordersTab, comment, s));
                    writer.newLine();
                }
                wrote = true;
            }
            if (!span.isEmpty()) {
                if (needDividerLine) {
                    writer.write(bordersTab + comment);
                    writer.newLine();
                }
                for (String s : groupRangesBaseOnLength(rangeTitle + " (Span)", parEqual, delimiter, span.getRanges(), 120)) {
                    writer.write(MouseStrings.format("{0}{1} {2}", bordersTab, comment, s));
                    writer.newLine();
                }
                wrote = true;
            }
            return wrote;
        }

        if (configVal instanceof ConfigValNumberImpl numVal && numVal.saveRange()) {
            RangeContainer<?> range = numVal.getRange();
            if (!range.isEmpty()) {
                if (needDividerLine) {
                    writer.write(bordersTab + comment);
                    writer.newLine();
                }
                for (String s : groupRangesBaseOnLength(
                        dictionary.getLocaleForLocale(numVal.getRangeLocaleType()), parEqual, delimiter, range.getRanges(), 120
                )) {
                    writer.write(MouseStrings.format("{0}{1} {2}", bordersTab, comment, s));
                    writer.newLine();
                }
                return true;
            }
        }

        if (configVal instanceof ConfigValSimpleListNumber<?> listNum) {
            RangeContainer<?> range = listNum.getRange();
            if (!range.isEmpty()) {
                if (needDividerLine) {
                    writer.write(bordersTab + comment);
                    writer.newLine();
                }
                for (String s : groupRangesBaseOnLength(rangeTitle, parEqual, delimiter, range.getRanges(), 120)) {
                    writer.write(MouseStrings.format("{0}{1} {2}", bordersTab, comment, s));
                    writer.newLine();
                }
                return true;
            }
        }

        if (configVal instanceof ConfigValVector3Impl<?, ?> vec3) {
            return writeVector3Ranges(writer, bordersTab, needDividerLine, rangeTitle,
                    vec3.getRangeX(), vec3.getRangeY(), vec3.getRangeZ());
        }

        if (configVal instanceof ConfigValSimpleListVector3<?, ?> listVec3) {
            return writeVector3Ranges(writer, bordersTab, needDividerLine, rangeTitle,
                    listVec3.getRangeX(), listVec3.getRangeY(), listVec3.getRangeZ());
        }

        return false;
    }

    @SuppressWarnings("DataFlowIssue")
    private boolean writeVector3Ranges(
            BufferedWriter writer, String bordersTab, boolean needDividerLine, String rangeTitle,
            RangeContainer<?> rx, RangeContainer<?> ry, RangeContainer<?> rz
    ) throws IOException {
        if (rx.isEmpty() && ry.isEmpty() && rz.isEmpty()) return false;
        if (needDividerLine) {
            writer.write(bordersTab + comment);
            writer.newLine();
        }
        List<String> axisParts = new ArrayList<>(3);
        if (!rx.isEmpty()) axisParts.add("X: " + formatRangeContainerInline(rx, parEqual));
        if (!ry.isEmpty()) axisParts.add("Y: " + formatRangeContainerInline(ry, parEqual));
        if (!rz.isEmpty()) axisParts.add("Z: " + formatRangeContainerInline(rz, parEqual));

        for (String s : MouseStrings.splitWordsBaseOnLength(rangeTitle + ": " + String.join(", ", axisParts), delimiter, 120)) {
            writer.write(MouseStrings.format("{0}{1} {2}", bordersTab, comment, s));
            writer.newLine();
        }
        return true;
    }

    private static String formatRangeContainerInline(RangeContainer<?> rc, String equal) {
        return rc.getRanges().stream()
                .filter(Objects::nonNull)
                .map(r -> "[" + MouseNumbers.formatObjectIfNumber(r.getMinValue(), true)
                        + " " + equal + " "
                        + MouseNumbers.formatObjectIfNumber(r.getMaxValue(), true) + "]")
                .collect(Collectors.joining(", "));
    }

    private void writeFormattedValueLines(
            BufferedWriter writer, String firstLinePrefix, String continuationPrefix,
            String declarationAndArrow, ConfigValImpl<?> configVal
    ) throws IOException {
        List<String> valLines = MocValueFormatter.formatValueForFile(configVal, 110);
        writer.write(firstLinePrefix + declarationAndArrow + (valLines.isEmpty() ? "" : valLines.get(0)));
        writer.newLine();

        for (int i = 1; i < valLines.size(); i++) {
            writer.write(continuationPrefix + valLines.get(i));
            writer.newLine();
        }
    }

    // ==================== Grouping utilities ====================

    private static String formatStateBadges(Set<ConfigState> states) {
        if (states.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        if (states.contains(ConfigState.NEW)) sb.append(stateNew).append(' ');
        if (states.contains(ConfigState.FROZEN)) sb.append(stateFrozen).append(' ');
        if (states.contains(ConfigState.EXPERIMENTAL)) sb.append(stateExperimental).append(' ');
        if (states.contains(ConfigState.DEPRECATED)) sb.append(stateDeprecated).append(' ');
        if (states.contains(ConfigState.UNUSED)) sb.append(stateUnused).append(' ');
        return sb.toString();
    }

    private static List<String> groupRangesBaseOnLength(
            @Nullable String title, @Nullable String equal, @Nullable String delimiter,
            @Nullable List<? extends Range<?>> input, int maxLength
    ) {
        if (input == null || input.isEmpty()) return Collections.emptyList();
        if (equal == null) equal = ":";
        if (delimiter == null) delimiter = " ";

        List<String> groups = new ArrayList<>();
        for (Range<?> val : input) {
            if (val != null) {
                groups.add('['
                        + MouseNumbers.formatObjectIfNumber(val.getMinValue(), true)
                        + ' ' + equal + ' '
                        + MouseNumbers.formatObjectIfNumber(val.getMaxValue(), true)
                        + ']');
            }
        }

        List<String> lines = new ArrayList<>();
        title = MouseStrings.trimWith(title, true, '\t');
        lines.add(title != null ? title + ": " : "");
        boolean first = true;
        for (String valLine : groups) {
            int    lineIndex = lines.size() - 1;
            String line      = lines.get(lineIndex);
            if (line.isEmpty()) lines.set(lineIndex, valLine);
            else if (valLine.length() + 2 <= (maxLength - line.length())) lines.set(lineIndex, line + (first ? "" : ", ") + valLine);
            else lines.add(delimiter + valLine);
            first = false;
        }
        return lines;
    }

    @SuppressWarnings("rawtypes")
    private static List<String> groupPredefinedBaseOnLength(
            @Nullable String title, @Nullable String equal, @Nullable String delimiter,
            @Nullable List<? extends PredefinedValue> input, int maxLength
    ) {
        if (input == null || input.isEmpty()) return Collections.emptyList();
        if (equal == null) equal = ":";
        if (delimiter == null) delimiter = " ";

        Map<Object, List<String>> groups = new LinkedHashMap<>();
        for (PredefinedValue<?> val : input) {
            if (val != null) {
                groups.computeIfAbsent(val.getValue(), k -> new ArrayList<>()).add(val.getName().getDisplayName());
            }
        }

        List<String> lines = new ArrayList<>();
        title = MouseStrings.trimWith(title, true, '\t');
        lines.add(title != null ? title + ": " : "");
        boolean first = true;
        for (Map.Entry<Object, List<String>> entry : groups.entrySet()) {
            String formattedKey = MouseNumbers.formatObjectIfNumber(entry.getKey(), false, true)
                    .replace("\r\n", " ").replace("\n", " ");
            String valLine = entry.getValue().stream().map(s -> "[" + s + "]").collect(Collectors.joining(", ", "«", "»"))
                    + " " + equal + " " + formattedKey;
            int    lineIndex = lines.size() - 1;
            String line      = lines.get(lineIndex);
            if (line.isEmpty()) lines.set(lineIndex, valLine);
            else if (valLine.length() + 2 <= (maxLength - line.length())) lines.set(lineIndex, line + (first ? "" : ", ") + valLine);
            else lines.add(delimiter + valLine);
            first = false;
        }
        return lines;
    }

    @SuppressWarnings("rawtypes")
    private static List<String> groupConstraintsBaseOnLength(
            MouseConfigImpl config,
            @Nullable String title, @Nullable String equal, @Nullable String delimiter, @Nullable String disabledState,
            @Nullable String constrDisabled, @Nullable String constrRelation, @Nullable String constrEqual,
            @Nullable String constrLess, @Nullable String constrMore, @Nullable String constrLessOrEqual,
            @Nullable String constrMoreOrEqual, @Nullable String constrNotEqual,
            List<? extends Constraint> constraints, int maxLength
    ) {
        if (constraints.isEmpty()) return Collections.emptyList();

        if (equal == null) equal = ":";
        if (delimiter == null) delimiter = " ";
        if (disabledState == null) disabledState = "Disabled";
        if (constrDisabled == null) constrDisabled = "DISABLED IF";
        if (constrRelation == null) constrRelation = "RELATION";
        if (constrEqual == null) constrEqual = "=";
        if (constrLess == null) constrLess = "<";
        if (constrMore == null) constrMore = ">";
        if (constrLessOrEqual == null) constrLessOrEqual = "<=";
        if (constrMoreOrEqual == null) constrMoreOrEqual = ">=";
        if (constrNotEqual == null) constrNotEqual = "!=";

        List<String> disabledGroup = new ArrayList<>();
        List<String> relationGroup = new ArrayList<>();

        for (Constraint<?> constraint : constraints) {
            String         path        = constraint.getPath();
            ConfigSectBase sect        = path != null ? config.getSectionBase(path) : null;
            String         displayName = sect != null ? sect.getName().getDisplayName() : (path != null ? path : "unknown");

            if (constraint.getConditionType() == Constraint.ConstraintConditionType.DISABLED) {
                disabledGroup.add(displayName + ' ' + equal + ' ' + disabledState);
            } else if (constraint.getConditionType() == Constraint.ConstraintConditionType.IN_RANGE) {
                RangeContainer<?> rc = constraint.getRange();
                if (rc != null && !rc.isEmpty()) {
                    disabledGroup.add(displayName + " ∈ " + formatRangeContainerInline(rc, equal));
                }
            } else {
                String op = switch (constraint.getConditionType()) {
                    case LESS -> constrLess;
                    case MORE -> constrMore;
                    case EQUAL -> constrEqual;
                    case NOT_EQUAL -> constrNotEqual;
                    case LESS_OR_EQUAL -> constrLessOrEqual;
                    case MORE_OR_EQUAL -> constrMoreOrEqual;
                    default -> equal;
                };

                if (constraint.getType() == Constraint.ConstraintType.DISABLED) {
                    if (constraint.hasSpecific()) {
                        disabledGroup.add(displayName + op + MouseNumbers.formatObjectIfNumber(constraint.getVal(), false));
                    } else {
                        disabledGroup.add(op + displayName);
                    }
                } else {
                    relationGroup.add(op + displayName);
                }
            }
        }

        List<String> lines = new ArrayList<>();
        title = MouseStrings.trimWith(title, true, '\t');
        if (title != null) lines.add(title + ": ");

        if (!disabledGroup.isEmpty()) {
            lines.add(delimiter + constrDisabled + ' ');
            boolean first = true;
            for (String valLine : disabledGroup) {
                int    lineIndex = lines.size() - 1;
                String line      = lines.get(lineIndex);
                if (line.isEmpty()) lines.set(lineIndex, valLine);
                else if (valLine.length() + 2 <= (maxLength - line.length())) lines.set(lineIndex, line + (first ? "" : ", ") + valLine);
                else lines.add(delimiter + delimiter + valLine);
                first = false;
            }
        }

        if (!relationGroup.isEmpty()) {
            lines.add(delimiter + constrRelation + ' ');
            boolean first = true;
            for (String valLine : relationGroup) {
                int    lineIndex = lines.size() - 1;
                String line      = lines.get(lineIndex);
                if (line.isEmpty()) lines.set(lineIndex, valLine);
                else if (valLine.length() + 2 <= (maxLength - line.length())) lines.set(lineIndex, line + (first ? "" : ", ") + valLine);
                else lines.add(delimiter + delimiter + valLine);
                first = false;
            }
        }

        return lines;
    }
}