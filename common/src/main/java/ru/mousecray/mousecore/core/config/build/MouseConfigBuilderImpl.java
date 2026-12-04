/*
 * ******************************************************************************
 *  * Copyright © 2026 mousecray
 *  * Licensed under the GNU Lesser General Public License, Version 3.0
 *  *****************************************************************************
 */

package ru.mousecray.mousecore.core.config.build;

import org.apache.commons.lang3.StringUtils;
import ru.mousecray.mousecore.api.DisplayName;
import ru.mousecray.mousecore.api.anno.MethodReturnsNonnullByDefault;
import ru.mousecray.mousecore.api.config.build.MouseConfigBuilder;
import ru.mousecray.mousecore.api.config.migration.ConfigMigrationStep;
import ru.mousecray.mousecore.api.config.par.ConfigParBase;
import ru.mousecray.mousecore.api.config.sect.ConfigSect;
import ru.mousecray.mousecore.api.config.sect.ConfigSectBase;
import ru.mousecray.mousecore.api.config.utils.ConfigDictionary;
import ru.mousecray.mousecore.api.config.utils.ConfigLang;
import ru.mousecray.mousecore.api.config.utils.ConfigSide;
import ru.mousecray.mousecore.api.customtype.CustomType;
import ru.mousecray.mousecore.api.customtype.type.IValType;
import ru.mousecray.mousecore.api.log.MouseLogger;
import ru.mousecray.mousecore.api.utils.MouseStrings;
import ru.mousecray.mousecore.core.config.MouseConfigImpl;
import ru.mousecray.mousecore.core.config.build.par.ConfigParameterBuilderImpl;
import ru.mousecray.mousecore.core.config.build.par.group.ConfigParameterGroupBuilderImpl;
import ru.mousecray.mousecore.core.config.build.struct.ConfigDictionaryBuilderImpl;
import ru.mousecray.mousecore.core.config.build.struct.ConfigSectionBuilderImpl;
import ru.mousecray.mousecore.core.config.migration.ConfigMigrator;
import ru.mousecray.mousecore.core.config.sync.ConfigSyncManager;
import ru.mousecray.mousecore.core.config.utils.ConfigDictionaryImpl;
import ru.mousecray.mousecore.core.config.utils.ConfigLangLoader;

import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import java.util.*;
import java.util.function.Consumer;

@MethodReturnsNonnullByDefault
@ParametersAreNonnullByDefault
public final class MouseConfigBuilderImpl implements MouseConfigBuilder {
    private final          String                                  name;
    private final          String                                  folderName;
    @Nullable public final MouseLogger                             logger;
    private final          String                                  modId;
    public                 SortedMap<String, List<ConfigSectBase>> sections        = new TreeMap<>(
            Comparator
                    .<String, Integer>comparing(k -> StringUtils.countMatches(k, "."))
                    .thenComparing(k -> k)
    );
    public                 boolean                                 autoDisable     = false;
    private                int                                     syncSecInterval = 0;
    private                int                                     saveSecInterval = 0;
    private                ConfigSide                              defaultSide     = ConfigSide.COMMON;
    private                boolean                                 threadSafe      = false;

    private final     ConfigDictionaryBuilderImpl dictionaryBuilder;
    @Nullable private MouseConfigImpl             builtConfig;

    private       int            schemaVersion = 1;
    private final ConfigMigrator migrator      = new ConfigMigrator();

    private final Map<String, List<Consumer<Map<ConfigLang, String>>>> pendingTranslations = new HashMap<>();

    private MouseConfigBuilderImpl(String modId, String name, String folderName, @Nullable MouseLogger logger) {
        this.modId = Objects.requireNonNull(modId);
        this.name = Objects.requireNonNull(name);
        this.folderName = Objects.requireNonNull(folderName);
        this.logger = logger;
        dictionaryBuilder = ConfigDictionaryBuilderImpl.create(this);
    }

    public static MouseConfigBuilderImpl create(String modId, String name, String folderName) {
        return create(modId, name, folderName, null);
    }

    public static MouseConfigBuilderImpl create(String modId, String name, String folderName, @Nullable MouseLogger logger) {
        return new MouseConfigBuilderImpl(modId, name, folderName, logger);
    }

    @Override public ConfigDictionaryBuilderImpl createDictionary() { return dictionaryBuilder; }

    @Override public ConfigDictionaryBuilderImpl createDictionary(ConfigLang defaultWorkingLang) {
        dictionaryBuilder.setBaseLanguage(defaultWorkingLang);
        return dictionaryBuilder;
    }

    public boolean hasDictionary() {
        return true;
    }

    public ConfigDictionary getDictionary() {
        return builtConfig != null ? builtConfig.getDictionary() : dictionaryBuilder;
    }

    public ConfigDictionaryBuilderImpl getDictionaryBuilder() {
        return dictionaryBuilder;
    }

    @Override public MouseConfigBuilderImpl setDefaultSide(ConfigSide side) {
        defaultSide = Objects.requireNonNull(side);
        return this;
    }

    @Override public MouseConfigBuilderImpl setAutoDisable() {
        autoDisable = true;
        return this;
    }

    @Override public MouseConfigBuilderImpl enableConfigAutoSynchronization(int secInterval) {
        syncSecInterval = secInterval;
        return this;
    }

    @Override public MouseConfigBuilderImpl enableConfigAutoSaving(int secInterval) {
        saveSecInterval = secInterval;
        return this;
    }

    @Override public MouseConfigBuilderImpl setThreadSafe() {
        threadSafe = true;
        return this;
    }

    @SuppressWarnings("DataFlowIssue") @Override public ConfigSectionBuilderImpl createSection(@Nullable String path, String name, String displayName) {
        if (path == null) path = ".";
        else {
            String trim = MouseStrings.trimWith(path, true, '\t');
            if (!trim.startsWith(".")) trim = "." + trim;
            if (!trim.endsWith(".")) trim += ".";
            path = trim;
        }
        return ConfigSectionBuilderImpl.create(this, new DisplayName(name, displayName), path);
    }

    @SuppressWarnings("DataFlowIssue") @Override public ConfigParameterBuilderImpl createParameter(@Nullable String path, String name, String displayName) {
        if (path == null) path = ".";
        else {
            String trim = MouseStrings.trimWith(path, true, '\t');
            if (!trim.startsWith(".")) trim = "." + trim;
            if (!trim.endsWith(".")) trim += ".";
            path = trim;
        }
        if (StringUtils.countMatches(path, ".") < 2) {
            throw new IllegalArgumentException("MouseConfigImpl cannot contains Parameter without a section. " +
                    "Wrong Parameter name: \"" + name + "\"");
        }
        return ConfigParameterBuilderImpl.create(this, new DisplayName(name, displayName), path);
    }

    @SuppressWarnings("DataFlowIssue") @Override public <T extends CustomType<?>> ConfigParameterGroupBuilderImpl<T> createParameterGroup(
            @Nullable String path, String name, String displayName, IValType valType, Class<T> typeClass
    ) {
        if (path == null) path = ".";
        else {
            String trim = MouseStrings.trimWith(path, true, '\t');
            if (!trim.startsWith(".")) trim = "." + trim;
            if (!trim.endsWith(".")) trim += ".";
            path = trim;
        }
        if (StringUtils.countMatches(path, ".") < 2) {
            throw new IllegalArgumentException("MouseConfigImpl cannot contains Parameter without a section. " +
                    "Wrong Parameter name: \"" + name + "\"");
        }
        return ConfigParameterGroupBuilderImpl.create(this, path, new DisplayName(name, displayName), valType, typeClass);
    }

    @Override public MouseConfigBuilderImpl setSchemaVersion(int version) {
        if (version < 1) throw new IllegalArgumentException("schemaVersion must be >= 1");
        schemaVersion = version;
        return this;
    }

    @Override public MouseConfigBuilderImpl createMigration(int fromVersion, int toVersion, ConfigMigrationStep step) {
        migrator.addMigration(fromVersion, toVersion, step);
        return this;
    }

    public void putSection(String path, ConfigSect section) {
        sections.computeIfAbsent(path, k -> new ArrayList<>()).add(section);
        if (builtConfig != null) builtConfig.putForPath(path, section);
    }

    public void putParameter(String path, ConfigParBase<?> par) {
        sections.computeIfAbsent(path, k -> new ArrayList<>()).add(par);
        if (builtConfig != null) {
            builtConfig.putForPath(path, par);
        }
    }

    public String getModId() { return modId; }

    public void requestTranslation(String key, Consumer<Map<ConfigLang, String>> callback) {
        if (builtConfig != null) {
            Map<String, Map<ConfigLang, String>> loaded = ConfigLangLoader.loadRequestedKeys(modId, Collections.singleton(key));
            callback.accept(loaded.getOrDefault(key, Collections.emptyMap()));
        } else {
            pendingTranslations.computeIfAbsent(key, k -> new ArrayList<>()).add(callback);
        }
    }

    @Override public MouseConfigImpl buildConfig() {
        if (!pendingTranslations.isEmpty()) {
            Map<String, Map<ConfigLang, String>> loaded = ConfigLangLoader.loadRequestedKeys(modId, pendingTranslations.keySet());
            for (Map.Entry<String, List<Consumer<Map<ConfigLang, String>>>> entry : pendingTranslations.entrySet()) {
                Map<ConfigLang, String> translations = loaded.getOrDefault(entry.getKey(), Collections.emptyMap());
                for (Consumer<Map<ConfigLang, String>> callback : entry.getValue()) callback.accept(translations);
            }
            pendingTranslations.clear();
        }

        ConfigDictionaryImpl finalDict = dictionaryBuilder.buildInternal();

        MouseConfigImpl config = new MouseConfigImpl(
                modId, folderName, name, logger, finalDict,
                syncSecInterval, saveSecInterval, defaultSide, threadSafe,
                schemaVersion, migrator
        );

        builtConfig = config;

        sections.forEach((p, list) -> list.stream().filter(base -> !config.putForPath(p, base)).forEach(base -> {
            throw new IllegalStateException("MouseConfigBuilderImpl got value with non-existent path (Value: \""
                    + base.getName().getInternalName() + "\", Path: \"" + p + "\"");
        }));

        config.markBuilt(true);
        config.reloadCache();
        config.syncListeners();
        ConfigSyncManager.register(config);
        return config;
    }
}