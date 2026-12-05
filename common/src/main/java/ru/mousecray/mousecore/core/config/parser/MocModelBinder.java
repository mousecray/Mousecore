/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.core.config.parser;

import ru.mousecray.mousecore.api.DisplayName;
import ru.mousecray.mousecore.api.anno.MethodReturnsNonnullByDefault;
import ru.mousecray.mousecore.api.config.sect.ConfigSectBase;
import ru.mousecray.mousecore.api.config.utils.ConfigLang;
import ru.mousecray.mousecore.api.config.utils.ValueParseResult;
import ru.mousecray.mousecore.api.config.val.ConfigVal;
import ru.mousecray.mousecore.api.container.ImmutableDisplayNameMap;
import ru.mousecray.mousecore.api.customtype.CustomType;
import ru.mousecray.mousecore.api.log.ConsoleColor;
import ru.mousecray.mousecore.api.log.LogPrefixes;
import ru.mousecray.mousecore.api.log.MouseLogger;
import ru.mousecray.mousecore.core.config.MouseConfigImpl;
import ru.mousecray.mousecore.core.config.io.IOResultImpl;
import ru.mousecray.mousecore.core.config.migration.ConfigBackupManager;
import ru.mousecray.mousecore.core.config.migration.ConfigStructureMeta;
import ru.mousecray.mousecore.core.config.par.ConfigParBaseImpl;
import ru.mousecray.mousecore.core.config.par.ConfigParDisablerImpl;
import ru.mousecray.mousecore.core.config.par.ConfigParImpl;
import ru.mousecray.mousecore.core.config.par.group.ConfigParGroupImpl;
import ru.mousecray.mousecore.core.config.parser.ast.*;
import ru.mousecray.mousecore.core.config.sect.ConfigSectBaseImpl;
import ru.mousecray.mousecore.core.config.sect.ConfigSectImpl;
import ru.mousecray.mousecore.core.config.val.ConfigValImpl;
import ru.mousecray.mousecore.core.config.val.minecraft.ConfigValTagImpl;

import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import java.io.File;
import java.util.*;

@ParametersAreNonnullByDefault
@MethodReturnsNonnullByDefault
public final class MocModelBinder {

    private MocModelBinder() { }

    public static IOResultImpl bind(MocDocumentNode document, MouseConfigImpl config, File configFile, @Nullable MouseLogger logger) {
        Objects.requireNonNull(document);
        Objects.requireNonNull(config);

        int fileVersion   = document.getSchemaVersion() != null ? document.getSchemaVersion() : 1;
        int targetVersion = config.getSchemaVersion();

        // 1. Loading binary structure metadata
        File                metaFile     = ConfigStructureMeta.getMetaFile(config.getPath(), config.getName());
        ConfigStructureMeta oldMeta      = ConfigStructureMeta.load(metaFile, logger);
        Set<String>         renamedPaths = new HashSet<>();

        // 2. Migration when the file schema version is outdated
        Map<String, String> migratedData = null;
        boolean             hasMigration = false;
        if (fileVersion < targetVersion) {
            ConfigBackupManager.createBackup(configFile, config.getName(), fileVersion, logger);
            Map<String, String> rawFlatData = collectFlatRawData(document, config);
            migratedData = config.getMigrator().migrate(fileVersion, targetVersion, rawFlatData, renamedPaths, logger);
            hasMigration = config.getMigrator().canMigrate(fileVersion, targetVersion);
        }

        // 3. Main AST traversal and binding to MouseConfigImpl
        for (MocNode rootChild : document.getChildren()) {
            if (rootChild instanceof MocSectionNode sectionNode) {
                ConfigSectImpl matchingSection = findRootSection(config, sectionNode.getName());
                if (matchingSection != null) {
                    bindSection(sectionNode, matchingSection, hasMigration, logger);
                } else if (!hasMigration) {
                    logWarn(logger, "Section '{0}' from config file was not found in schema at {1}",
                            sectionNode.getName(), sectionNode.position());
                }
            }
        }

        // 4. Applying migration results (renamed, transformed, or newly added paths)
        if (migratedData != null && !migratedData.isEmpty()) {
            applyMigratedEntries(migratedData, config, logger);
        }

        // 5. Updating and saving ConfigStructureMeta + managing the NEW status (🔥)
        Set<String> currentPaths = config.collectAllStructuralPaths();
        int         currentHash  = ConfigStructureMeta.computeStructureHash(currentPaths);

        ConfigStructureMeta activeMeta;
        if (oldMeta != null && oldMeta.getSchemaVersion() == targetVersion && oldMeta.getStructureHash() == currentHash) {
            activeMeta = oldMeta;
        } else {
            boolean isFresh = (oldMeta == null);
            if (!renamedPaths.isEmpty()) {
                Set<String> expanded = new HashSet<>(renamedPaths);
                for (String path : renamedPaths) {
                    ConfigSectBase sect = config.getSectionBase(path);
                    if (sect instanceof ConfigParBaseImpl<?> par) {
                        par.getValues().forEach((dn, v) -> expanded.add(par.getFullInternalName() + "." + dn.getInternalName()));
                    }
                }
                renamedPaths.addAll(expanded);
            }
            activeMeta = ConfigStructureMeta.createForVersionTransition(targetVersion, currentPaths, oldMeta, renamedPaths, isFresh);
            activeMeta.save(metaFile, logger);
        }
        config.setStructureMeta(activeMeta);
        syncNewStates(config, activeMeta, metaFile, logger);

        // 6. If the language is specified in the header and is not fixed by the dictionary,
        // we can log the mismatch (whether to switch or keep is determined by the dictionary policy)
        if (document.getLanguageCode() != null) {
            ConfigLang fileLang = ConfigLang.fromMinecraftCode(document.getLanguageCode());
            if (fileLang != null && !config.getDictionary().isDynamicLanguage() && logger != null) {
                logger.atDebug().log("Config '{0}' loaded from file written in language '{1}'", config.getName(), fileLang);
            }
        }

        // 7. Final structure validation
        validateConfiguredStructure(config, logger);

        return IOResultImpl.createSuccess();
    }

    // ==================== Binding AST nodes ====================

    private static void bindSection(MocSectionNode node, ConfigSectImpl section, boolean hasMigration, @Nullable MouseLogger logger) {
        section.setByConfig = true;

        if (node.getDisabler() != null) {
            bindSectionDisabler(node.getDisabler(), section, logger);
        }

        for (MocNode childNode : node.getChildren()) {
            if (childNode instanceof MocDisablerNode disablerNode) {
                bindSectionDisabler(disablerNode, section, logger);
            } else if (childNode instanceof MocSectionNode subSectionNode) {
                ConfigSectBaseImpl child = findChild(section, subSectionNode.getName());
                if (child instanceof ConfigSectImpl childSect) {
                    bindSection(subSectionNode, childSect, hasMigration, logger);
                } else if (!hasMigration) {
                    logWarn(logger, "SubSection '{0}' was not found in parent '{1}' at {2}",
                            subSectionNode.getName(), section.getFullInternalName(), subSectionNode.position());
                }
            } else if (childNode instanceof MocGroupNode groupNode) {
                ConfigSectBaseImpl child = findChild(section, groupNode.getName());
                if (child instanceof ConfigParGroupImpl<?> group) {
                    bindGroup(groupNode, group, hasMigration, logger);
                } else if (!hasMigration) {
                    logWarn(logger, "ParameterGroup '{0}' was not found in section '{1}' at {2}",
                            groupNode.getName(), section.getFullInternalName(), groupNode.position());
                }
            } else if (childNode instanceof MocParameterNode paramNode) {
                ConfigSectBaseImpl child = findChild(section, paramNode.name());
                if (child instanceof ConfigParImpl<?> par) {
                    bindParameter(paramNode, par, logger);
                } else if (!hasMigration) {
                    logWarn(logger, "Parameter '{0}' was not found in section '{1}' at {2}",
                            paramNode.name(), section.getFullInternalName(), paramNode.position());
                }
            }
        }
    }

    private static void bindSectionDisabler(MocDisablerNode node, ConfigSectImpl section, @Nullable MouseLogger logger) {
        if (!section.canBeDisabled() || section.disablePar == null) {
            logWarn(logger, "Section '{0}' cannot be disabled, but disabler '{1}' was found at {2}",
                    section.getFullInternalName(), node.name(), node.position());
            return;
        }

        ConfigParDisablerImpl disPar = section.disablePar;
        ValueParseResult      result = disPar.setDisabledRaw(node.rawValue());
        disPar.setByConfig = result.isCanBePassed();
        disPar.getConfigVal().setByConfig = result.isCanBePassed();
        // Do NOT call section.setDisabled() here: loadInternal() runs reloadCacheDirect() after full binding,
        // which syncs isDisabled & propagates structurally without mid-parse listener/network side effects.

        if (result.isError()) {
            logWarn(logger, "Invalid value '{0}' for SectionDisabler '{1}' at {2}",
                    node.rawValue(), disPar.getName().getDisplayName(), node.position());
        }
    }

    private static void bindGroup(MocGroupNode node, ConfigParGroupImpl<?> group, boolean hasMigration, @Nullable MouseLogger logger) {
        group.setByConfig = true;

        if (node.getDisabler() != null) {
            bindGroupDisabler(node.getDisabler(), group, logger);
        }

        for (MocNode childNode : node.getChildren()) {
            if (childNode instanceof MocDisablerNode disablerNode) {
                bindGroupDisabler(disablerNode, group, logger);
            } else if (childNode instanceof MocParameterNode subParamNode) {
                bindGroupSubParameter(subParamNode, group, hasMigration, logger);
            }
        }
    }

    private static void bindGroupDisabler(MocDisablerNode node, ConfigParGroupImpl<?> group, @Nullable MouseLogger logger) {
        if (!group.canBeDisabled() || group.disablePar == null) {
            logWarn(logger, "ParameterGroup '{0}' cannot be disabled, but disabler '{1}' was found at {2}",
                    group.getFullInternalName(), node.name(), node.position());
            return;
        }

        ConfigParDisablerImpl disPar = group.disablePar;
        ValueParseResult      result = disPar.setDisabledRaw(node.rawValue());
        disPar.setByConfig = result.isCanBePassed();
        disPar.getConfigVal().setByConfig = result.isCanBePassed();
        // Do NOT call group.setDisabled() here: loadInternal() runs reloadCacheDirect() after full binding.

        if (result.isError()) {
            logWarn(logger, "Invalid value '{0}' for ParGroupDisabler '{1}' at {2}",
                    node.rawValue(), disPar.getName().getDisplayName(), node.position());
        }
    }


    private static void bindGroupSubParameter(
            MocParameterNode node, ConfigParGroupImpl<?> group, boolean hasMigration, @Nullable MouseLogger logger
    ) {
        ConfigVal<?> valChild = findGroupValue(group, node.name());
        if (valChild instanceof ConfigValImpl<?> impl) {
            applyRawToVal(impl, node.rawValue(), node.position(),
                    group.getFullInternalName() + "." + node.name(), logger);
        } else if (!hasMigration) {
            logWarn(logger, "Value '{0}' of ParameterGroup '{1}' was not found in schema at {2}",
                    node.name(), group.getFullInternalName(), node.position());
        }
    }

    private static void bindParameter(MocParameterNode node, ConfigParImpl<?> parameter, @Nullable MouseLogger logger) {
        parameter.setByConfig = true;
        applyRawToVal(parameter.getConfigVal(), node.rawValue(), node.position(), parameter.getFullInternalName(), logger);
    }

    private static void applyRawToVal(
            ConfigValImpl<?> configVal, String rawValue,
            ru.mousecray.mousecore.core.config.parser.lexer.SourcePosition pos,
            String fullName, @Nullable MouseLogger logger
    ) {
        String           normalized = MocValueFormatter.normalizeRawValueForType(configVal, rawValue);
        ValueParseResult result     = configVal.setValueRaw(normalized);

        // Fallback handling of '#' for ConfigValTagImpl
        // (if MinecraftTagType.parse expects it without '#' or with '#')
        if (result.isError() && configVal instanceof ConfigValTagImpl) {
            String           alt       = normalized.startsWith("#") ? normalized.substring(1) : "#" + normalized;
            ValueParseResult altResult = configVal.setValueRaw(alt);
            if (altResult.isCanBePassed()) result = altResult;
        }

        configVal.setByConfig = result.isCanBePassed();

        if (result.isError()) {
            logWarn(logger, "Failed to parse value '{0}' for '{1}' at {2}", rawValue, fullName, pos);
        } else if (result.isAdapted()) {
            logWarn(logger, "Value '{0}' for '{1}' was adapted to valid range/format at {2}", rawValue, fullName, pos);
        }
    }

    // ==================== Migration and Meta ====================

    private static Map<String, String> collectFlatRawData(MocDocumentNode document, MouseConfigImpl config) {
        Map<String, String> data = new LinkedHashMap<>();
        for (MocNode child : document.getChildren()) {
            if (child instanceof MocSectionNode sectNode) {
                ConfigSectImpl matched    = findRootSection(config, sectNode.getName());
                String         pathPrefix = matched != null ? matched.getName().getInternalName() : sectNode.getName();
                collectSectionFlat(sectNode, matched, pathPrefix, data);
            }
        }
        return data;
    }

    private static void collectSectionFlat(
            MocSectionNode node, @Nullable ConfigSectImpl matchedSect, String prefix, Map<String, String> out
    ) {
        if (node.getDisabler() != null) {
            String disKey = (matchedSect != null && matchedSect.disablePar != null)
                    ? matchedSect.disablePar.getName().getInternalName()
                    : node.getDisabler().name();
            out.put(prefix + "." + disKey, node.getDisabler().rawValue());
        }

        for (MocNode child : node.getChildren()) {
            if (child instanceof MocSectionNode subSect) {
                ConfigSectBaseImpl mSub       = matchedSect != null ? findChild(matchedSect, subSect.getName()) : null;
                ConfigSectImpl     casted     = mSub instanceof ConfigSectImpl s ? s : null;
                String             nextPrefix = prefix + "." + (casted != null ? casted.getName().getInternalName() : subSect.getName());
                collectSectionFlat(subSect, casted, nextPrefix, out);
            } else if (child instanceof MocGroupNode grp) {
                ConfigSectBaseImpl    mGrp      = matchedSect != null ? findChild(matchedSect, grp.getName()) : null;
                ConfigParGroupImpl<?> casted    = mGrp instanceof ConfigParGroupImpl<?> g ? g : null;
                String                grpPrefix = prefix + "." + (casted != null ? casted.getName().getInternalName() : grp.getName());
                if (grp.getDisabler() != null) {
                    String disKey = (casted != null && casted.disablePar != null)
                            ? casted.disablePar.getName().getInternalName()
                            : grp.getDisabler().name();
                    out.put(grpPrefix + "." + disKey, grp.getDisabler().rawValue());
                }
                for (MocNode gChild : grp.getChildren()) {
                    if (gChild instanceof MocParameterNode subPar) {
                        ConfigVal<?> mVal = casted != null ? findGroupValue(casted, subPar.name()) : null;
                        String       key  = subPar.name();
                        if (mVal != null && casted != null) {
                            for (ImmutableDisplayNameMap.Entry<ConfigVal<?>> e : casted.getValues()) {
                                if (e.value() == mVal) {
                                    key = e.key().getInternalName();
                                    break;
                                }
                            }
                        }
                        out.put(grpPrefix + "." + key, subPar.rawValue());
                    }
                }
            } else if (child instanceof MocParameterNode par) {
                ConfigSectBaseImpl mPar = matchedSect != null ? findChild(matchedSect, par.name()) : null;
                String             key  = mPar != null ? mPar.getName().getInternalName() : par.name();
                out.put(prefix + "." + key, par.rawValue());
            }
        }
    }

    private static void applyMigratedEntries(Map<String, String> migratedData, MouseConfigImpl config, @Nullable MouseLogger logger) {
        for (Map.Entry<String, String> entry : migratedData.entrySet()) {
            ConfigVal<? extends CustomType<?>> val = config.getVal(entry.getKey());
            if (val instanceof ConfigValImpl<?> impl) {
                String           normalized = MocValueFormatter.normalizeRawValueForType(impl, entry.getValue());
                ValueParseResult res        = impl.setValueRaw(normalized);
                impl.setByConfig = res.isCanBePassed();
                if (impl.getOwner() != null) {
                    impl.getOwner().setByConfig = true;
                    if (impl.getOwner().parent != null) {
                        impl.getOwner().parent.setByConfig = true;
                    }
                }
                if (res.isError()) {
                    logWarn(logger, "Migrated value '{0}' failed to parse for '{1}'", entry.getValue(), entry.getKey());
                }
            }
        }
    }

    private static void syncNewStates(
            MouseConfigImpl config, ConfigStructureMeta meta, File metaFile, @Nullable MouseLogger logger
    ) {
        boolean dismissedAny = false;

        for (ConfigSectBase base : config.getChildrenRecursively()) {
            if (!(base instanceof ConfigSectBaseImpl section)) continue;
            String sectPath = section.getFullInternalName();
            if (section instanceof ConfigParBaseImpl<?> par) {
                boolean anySubNew = false;
                for (ImmutableDisplayNameMap.Entry<ConfigVal<?>> entry : par.getValues()) {
                    if (entry.value() instanceof ConfigValImpl<?> valImpl) {
                        String  valPath   = sectPath + "." + entry.key().getInternalName();
                        boolean isPending = meta.isPendingNew(sectPath) || meta.isPendingNew(valPath);

                        if (isPending) {
                            // If the user has already changed the value manually, clear the NEW flag
                            if (valImpl.setByConfig && !Objects.equals(valImpl.value, valImpl.getDefaultValue())) {
                                dismissedAny |= meta.dismissNew(sectPath);
                                dismissedAny |= meta.dismissNew(valPath);
                                valImpl.markNew(false);
                            } else {
                                valImpl.markNew(true);
                                anySubNew = true;
                            }
                        }
                    }
                }
                par.markNew(anySubNew);
            } else if (meta.isPendingNew(sectPath)) {
                section.markNew(true);
            }
        }

        if (dismissedAny) {
            meta.save(metaFile, logger);
        }
    }

    // ==================== Lookup by DisplayName / InternalName ====================

    @Nullable
    private static ConfigSectImpl findRootSection(MouseConfigImpl config, String name) {
        ConfigSectImpl byDisplay = config.sections.getByDisplayName(name);
        if (byDisplay != null) return byDisplay;

        ConfigSectImpl byInternal = config.sections.getByInternalName(name);
        if (byInternal != null) return byInternal;

        for (ImmutableDisplayNameMap.Entry<ConfigSectImpl> entry : config.sections) {
            DisplayName dn = entry.key();
            if (dn.matches(name) || dn.getDisplayName().equalsIgnoreCase(name) || dn.getInternalName().equalsIgnoreCase(name)) {
                return entry.value();
            }
        }
        return null;
    }

    @Nullable
    private static ConfigSectBaseImpl findChild(ConfigSectBaseImpl parent, String name) {
        if (!parent.hasChildren()) return null;

        ConfigSectBaseImpl child = parent.getChildByDisplayName(name);
        if (child != null) return child;

        child = parent.getChild(name);
        if (child != null) return child;

        for (ImmutableDisplayNameMap.Entry<ConfigSectBaseImpl> entry : parent.getChildren()) {
            DisplayName dn = entry.key();
            if (dn.matches(name) || dn.getDisplayName().equalsIgnoreCase(name) || dn.getInternalName().equalsIgnoreCase(name)) {
                return entry.value();
            }
        }
        return null;
    }

    @Nullable
    private static ConfigVal<?> findGroupValue(ConfigParGroupImpl<?> group, String name) {
        ConfigVal<?> val = group.getValByDisplayName(name);
        if (val != null) return val;

        val = group.getConfigVal(name);
        if (val != null) return val;

        for (ImmutableDisplayNameMap.Entry<ConfigVal<?>> entry : group.getValues()) {
            DisplayName dn = entry.key();
            if (dn.matches(name) || dn.getDisplayName().equalsIgnoreCase(name) || dn.getInternalName().equalsIgnoreCase(name)) {
                return entry.value();
            }
        }
        return null;
    }

    // ==================== Structure validation ====================

    private static void validateConfiguredStructure(MouseConfigImpl config, @Nullable MouseLogger logger) {
        if (logger == null) return;

        for (ConfigSectBase base : config.getChildrenRecursively()) {
            if (!(base instanceof ConfigSectBaseImpl section)) continue;

            if (section.canBeDisabled() && section instanceof ConfigSectImpl sect) {
                if (sect.disablePar != null && !sect.disablePar.setByConfig) {
                    logWarn(logger, "SectionDisabler '{0}' is not found or corrupted", section.getFullInternalName());
                }
            }
            if (section.canBeDisabled() && section instanceof ConfigParGroupImpl<?> group) {
                if (group.disablePar != null && !group.disablePar.setByConfig) {
                    logWarn(logger, "ParGroupDisabler '{0}' is not found or corrupted", section.getFullInternalName());
                }
            }

            if (section instanceof ConfigSectImpl) {
                if (!section.setByConfig) {
                    logWarn(logger, "Section '{0}' is not found or corrupted", section.getFullInternalName());
                }
            } else if (section instanceof ConfigParImpl<?> par) {
                if (!section.setByConfig) {
                    logWarn(logger, "Parameter '{0}' is not found or corrupted", section.getFullInternalName());
                }
                if (!par.getConfigVal().setByConfig) {
                    logWarn(logger, "Parameter Value '{0}' is not found or corrupted", section.getFullInternalName());
                }
            } else if (section instanceof ConfigParGroupImpl<?> group) {
                if (!section.setByConfig) {
                    logWarn(logger, "ParameterGroup '{0}' is not found or corrupted", section.getFullInternalName());
                }
                group.getValues().forEach((dn, val) -> {
                    if (val instanceof ConfigValImpl<?> valImpl && !valImpl.setByConfig) {
                        logWarn(logger, "Value '{0}' of ParameterGroup '{1}' is not found or corrupted",
                                dn.getDisplayName(), section.getFullInternalName());
                    }
                });
            }
        }
    }

    private static void logWarn(@Nullable MouseLogger logger, String message, Object... args) {
        if (logger != null) {
            logger.atWarn().withPrefix(LogPrefixes.CONFIG).withStyle(ConsoleColor.YELLOW_BG).log(message, args);
        }
    }
}