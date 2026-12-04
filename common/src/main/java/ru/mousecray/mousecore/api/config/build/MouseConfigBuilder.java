/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.config.build;

import ru.mousecray.mousecore.api.config.MouseConfig;
import ru.mousecray.mousecore.api.config.build.par.ConfigParameterBuilder;
import ru.mousecray.mousecore.api.config.build.par.group.ConfigParameterGroupBuilder;
import ru.mousecray.mousecore.api.config.build.struct.ConfigDictionaryBuilder;
import ru.mousecray.mousecore.api.config.build.struct.ConfigSectionBuilder;
import ru.mousecray.mousecore.api.config.migration.ConfigMigrationStep;
import ru.mousecray.mousecore.api.config.utils.ConfigLang;
import ru.mousecray.mousecore.api.config.utils.ConfigSide;
import ru.mousecray.mousecore.api.customtype.CustomType;
import ru.mousecray.mousecore.api.customtype.type.IValType;
import ru.mousecray.mousecore.api.log.MouseLogger;
import ru.mousecray.mousecore.api.platform.ConfigTypeFactory;

import javax.annotation.Nullable;

public interface MouseConfigBuilder {
    static MouseConfigBuilder create(String modId, String name, String folderName) {
        return create(modId, name, folderName, null);
    }

    static MouseConfigBuilder create(String modId, String name, String folderName, @Nullable MouseLogger logger) {
        return ConfigTypeFactory.getInstance().MOUSE_CONFIG_BUILDER(modId, name, folderName, logger);
    }
    
    ConfigDictionaryBuilder createDictionary();
    ConfigDictionaryBuilder createDictionary(ConfigLang defaultWorkingLang);
    MouseConfigBuilder setDefaultSide(ConfigSide side);
    MouseConfigBuilder setAutoDisable();
    MouseConfigBuilder enableConfigAutoSynchronization(int secInterval);
    MouseConfigBuilder enableConfigAutoSaving(int secInterval);
    MouseConfigBuilder setThreadSafe();
    ConfigSectionBuilder createSection(@Nullable String path, String name, String displayName);
    ConfigParameterBuilder createParameter(@Nullable String path, String name, String displayName);
    <T extends CustomType<?>> ConfigParameterGroupBuilder<T> createParameterGroup(
            @Nullable String path, String name, String displayName, IValType valType, Class<T> typeClass
    );
    MouseConfigBuilder setSchemaVersion(int version);
    MouseConfigBuilder createMigration(int fromVersion, int toVersion, ConfigMigrationStep step);
    MouseConfig buildConfig();
}