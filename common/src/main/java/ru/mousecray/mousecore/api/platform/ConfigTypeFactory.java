/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.platform;

import ru.mousecray.mousecore.api.DisplayName;
import ru.mousecray.mousecore.api.config.build.MouseConfigBuilder;
import ru.mousecray.mousecore.api.config.utils.Constraint;
import ru.mousecray.mousecore.api.config.utils.PredefinedValue;
import ru.mousecray.mousecore.api.log.MouseLogger;

import javax.annotation.Nullable;
import java.util.ServiceLoader;

public abstract class ConfigTypeFactory {
    @Nullable
    private static final ConfigTypeFactory INSTANCE = ServiceLoader
            .load(ConfigTypeFactory.class, ConfigTypeFactory.class.getClassLoader())
            .findFirst()
            .orElse(null);

    protected ConfigTypeFactory() { }

    public static ConfigTypeFactory getInstance() {
        if (INSTANCE == null) {
            throw new IllegalStateException(
                    """
                            ===============================================================
                            [Mousecore API] Critical error: ConfigTypeFactory implementation is missing!
                            The core mod ('mousecore-common') is not loaded or bootstrap failed.
                            Please, verify your mod installation or contact the author.
                            ==============================================================="""
            );
        }
        return INSTANCE;
    }

    public abstract Constraint.Builder CONSTRAINT_BUILDER();
    public abstract <T> PredefinedValue<T> PREDEFINED_VALUE(DisplayName displayName, T value);
    public abstract MouseConfigBuilder MOUSE_CONFIG_BUILDER(String modId, String name, String folderName, @Nullable MouseLogger logger);
}