/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.core.config.build.val.minecraft;

import ru.mousecray.mousecore.api.anno.MethodReturnsNonnullByDefault;
import ru.mousecray.mousecore.api.config.val.minecraft.ConfigValEffect;
import ru.mousecray.mousecore.api.customtype.values.minecraft.MinecraftEffectType;
import ru.mousecray.mousecore.core.config.build.par.AbstractConfigChildBuilderImpl;
import ru.mousecray.mousecore.core.config.build.val.base.AbstractConfigValueBuilderImpl;
import ru.mousecray.mousecore.core.config.val.minecraft.ConfigValEffectImpl;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.Objects;
import java.util.function.Consumer;

@MethodReturnsNonnullByDefault
@ParametersAreNonnullByDefault
public final class ConfigEffectBuilderImpl<BUILDER extends AbstractConfigChildBuilderImpl>
        extends AbstractConfigValueBuilderImpl<BUILDER, ConfigValEffect, MinecraftEffectType, ConfigEffectBuilderImpl<BUILDER>> {

    private ConfigEffectBuilderImpl(BUILDER parBuilder, Consumer<ConfigValEffect> onComplete) {
        super(parBuilder, MinecraftEffectType.SPEED, MinecraftEffectType.SPEED, onComplete);
    }

    public static <BUILDER extends AbstractConfigChildBuilderImpl> ConfigEffectBuilderImpl<BUILDER> create(
            BUILDER parBuilder, Consumer<ConfigValEffect> onComplete
    ) {
        return new ConfigEffectBuilderImpl<>(Objects.requireNonNull(parBuilder), onComplete);
    }

    public BUILDER buildEffect() {
        onComplete.accept(
                new ConfigValEffectImpl(
                        defaultValue, disabledValue, null,
                        genConstraints(), genConfigure()
                )
        );
        return parBuilder;
    }
}