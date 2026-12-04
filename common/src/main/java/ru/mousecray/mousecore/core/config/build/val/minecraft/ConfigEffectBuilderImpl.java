/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.core.config.build.val.minecraft;

import ru.mousecray.mousecore.api.anno.MethodReturnsNonnullByDefault;
import ru.mousecray.mousecore.api.config.build.par.AbstractConfigChildBuilder;
import ru.mousecray.mousecore.api.config.build.val.minecraft.ConfigEffectBuilder;
import ru.mousecray.mousecore.api.config.val.minecraft.ConfigValEffect;
import ru.mousecray.mousecore.api.customtype.values.minecraft.MinecraftEffectType;
import ru.mousecray.mousecore.core.config.build.val.base.AbstractConfigValueBuilderImpl;
import ru.mousecray.mousecore.core.config.val.minecraft.ConfigValEffectImpl;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.Objects;
import java.util.function.Consumer;

@MethodReturnsNonnullByDefault
@ParametersAreNonnullByDefault
public final class ConfigEffectBuilderImpl<BUILDER extends AbstractConfigChildBuilder>
        extends AbstractConfigValueBuilderImpl<BUILDER, ConfigValEffect, MinecraftEffectType, ConfigEffectBuilder<BUILDER>>
        implements ConfigEffectBuilder<BUILDER> {

    private ConfigEffectBuilderImpl(BUILDER parBuilder, Consumer<ConfigValEffect> onComplete) {
        super(parBuilder, MinecraftEffectType.SPEED, MinecraftEffectType.SPEED, onComplete);
    }

    public static <BUILDER extends AbstractConfigChildBuilder> ConfigEffectBuilderImpl<BUILDER> create(
            BUILDER parBuilder, Consumer<ConfigValEffect> onComplete
    ) {
        return new ConfigEffectBuilderImpl<>(Objects.requireNonNull(parBuilder), onComplete);
    }

    @Override public BUILDER buildEffect() {
        onComplete.accept(
                new ConfigValEffectImpl(
                        defaultValue, disabledValue, null,
                        genConstraints(), genConfigure()
                )
        );
        return parBuilder;
    }
}