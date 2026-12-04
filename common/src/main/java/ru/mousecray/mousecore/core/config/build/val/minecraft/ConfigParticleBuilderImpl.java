/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.core.config.build.val.minecraft;

import ru.mousecray.mousecore.api.anno.MethodReturnsNonnullByDefault;
import ru.mousecray.mousecore.api.config.build.par.AbstractConfigChildBuilder;
import ru.mousecray.mousecore.api.config.build.val.minecraft.ConfigParticleBuilder;
import ru.mousecray.mousecore.api.config.val.minecraft.ConfigValParticle;
import ru.mousecray.mousecore.api.customtype.values.minecraft.MinecraftParticleType;
import ru.mousecray.mousecore.core.config.build.val.base.AbstractConfigValueBuilderImpl;
import ru.mousecray.mousecore.core.config.val.minecraft.ConfigValParticleImpl;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.Objects;
import java.util.function.Consumer;

@MethodReturnsNonnullByDefault
@ParametersAreNonnullByDefault
public final class ConfigParticleBuilderImpl<BUILDER extends AbstractConfigChildBuilder>
        extends AbstractConfigValueBuilderImpl<BUILDER, ConfigValParticle, MinecraftParticleType, ConfigParticleBuilder<BUILDER>>
        implements ConfigParticleBuilder<BUILDER> {

    private ConfigParticleBuilderImpl(BUILDER parBuilder, Consumer<ConfigValParticle> onComplete) {
        super(parBuilder, MinecraftParticleType.POOF, MinecraftParticleType.POOF, onComplete);
    }

    public static <BUILDER extends AbstractConfigChildBuilder> ConfigParticleBuilderImpl<BUILDER> create(
            BUILDER parBuilder, Consumer<ConfigValParticle> onComplete
    ) {
        return new ConfigParticleBuilderImpl<>(Objects.requireNonNull(parBuilder), onComplete);
    }

    @Override public BUILDER buildParticle() {
        onComplete.accept(
                new ConfigValParticleImpl(
                        defaultValue, disabledValue, null,
                        genConstraints(), genConfigure()
                )
        );
        return parBuilder;
    }
}