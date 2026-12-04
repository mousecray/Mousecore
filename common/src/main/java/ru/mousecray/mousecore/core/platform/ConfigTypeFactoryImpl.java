/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.core.platform;

import ru.mousecray.mousecore.api.DisplayName;
import ru.mousecray.mousecore.api.config.build.MouseConfigBuilder;
import ru.mousecray.mousecore.api.config.utils.Constraint;
import ru.mousecray.mousecore.api.config.utils.PredefinedValue;
import ru.mousecray.mousecore.api.log.MouseLogger;
import ru.mousecray.mousecore.api.platform.ConfigTypeFactory;
import ru.mousecray.mousecore.core.config.build.MouseConfigBuilderImpl;
import ru.mousecray.mousecore.core.config.utils.ConstraintImpl;
import ru.mousecray.mousecore.core.config.utils.PredefinedValueImpl;

import javax.annotation.Nullable;

public final class ConfigTypeFactoryImpl extends ConfigTypeFactory {
    public ConfigTypeFactoryImpl()                                                             { }

    @Override public Constraint.Builder CONSTRAINT_BUILDER()                                   { return new ConstraintImpl.BuilderImpl(); }

    @Override public <T> PredefinedValue<T> PREDEFINED_VALUE(DisplayName displayName, T value) { return new PredefinedValueImpl<>(displayName, value); }

    @Override
    public MouseConfigBuilder MOUSE_CONFIG_BUILDER(String modId, String name, String folderName, @Nullable MouseLogger logger) {
        return MouseConfigBuilderImpl.create(modId, name, folderName, logger);
    }
}