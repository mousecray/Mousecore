/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.core.config.build.val.minecraft;

import ru.mousecray.mousecore.api.anno.MethodReturnsNonnullByDefault;
import ru.mousecray.mousecore.api.config.build.par.AbstractConfigChildBuilder;
import ru.mousecray.mousecore.api.config.build.val.minecraft.ConfigEntityBuilder;
import ru.mousecray.mousecore.api.config.val.minecraft.ConfigValEntity;
import ru.mousecray.mousecore.api.customtype.values.minecraft.MinecraftEntityType;
import ru.mousecray.mousecore.core.config.build.val.base.AbstractConfigValueBuilderImpl;
import ru.mousecray.mousecore.core.config.val.minecraft.ConfigValEntityImpl;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.Objects;
import java.util.function.Consumer;

@MethodReturnsNonnullByDefault
@ParametersAreNonnullByDefault
public final class ConfigEntityBuilderImpl<BUILDER extends AbstractConfigChildBuilder>
        extends AbstractConfigValueBuilderImpl<BUILDER, ConfigValEntity, MinecraftEntityType, ConfigEntityBuilder<BUILDER>>
        implements ConfigEntityBuilder<BUILDER> {

    private ConfigEntityBuilderImpl(BUILDER parBuilder, Consumer<ConfigValEntity> onComplete) {
        super(parBuilder, MinecraftEntityType.SHEEP, MinecraftEntityType.SHEEP, onComplete);
    }

    public static <BUILDER extends AbstractConfigChildBuilder> ConfigEntityBuilderImpl<BUILDER> create(
            BUILDER parBuilder, Consumer<ConfigValEntity> onComplete
    ) {
        return new ConfigEntityBuilderImpl<>(Objects.requireNonNull(parBuilder), onComplete);
    }

    @Override public BUILDER buildEntity() {
        onComplete.accept(
                new ConfigValEntityImpl(
                        defaultValue, disabledValue, null,
                        genConstraints(), genConfigure()
                )
        );
        return parBuilder;
    }
}