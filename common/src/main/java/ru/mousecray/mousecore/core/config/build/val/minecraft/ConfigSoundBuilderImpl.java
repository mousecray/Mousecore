/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.core.config.build.val.minecraft;

import net.minecraft.sounds.SoundEvents;
import ru.mousecray.mousecore.api.anno.MethodReturnsNonnullByDefault;
import ru.mousecray.mousecore.api.config.build.par.AbstractConfigChildBuilder;
import ru.mousecray.mousecore.api.config.build.val.minecraft.ConfigSoundBuilder;
import ru.mousecray.mousecore.api.config.val.minecraft.ConfigValSound;
import ru.mousecray.mousecore.api.customtype.values.minecraft.MinecraftSoundType;
import ru.mousecray.mousecore.core.config.build.val.base.AbstractConfigValueBuilderImpl;
import ru.mousecray.mousecore.core.config.val.minecraft.ConfigValSoundImpl;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.Objects;
import java.util.function.Consumer;

@MethodReturnsNonnullByDefault
@ParametersAreNonnullByDefault
public final class ConfigSoundBuilderImpl<BUILDER extends AbstractConfigChildBuilder>
        extends AbstractConfigValueBuilderImpl<BUILDER, ConfigValSound, MinecraftSoundType, ConfigSoundBuilder<BUILDER>>
        implements ConfigSoundBuilder<BUILDER> {

    private ConfigSoundBuilderImpl(BUILDER parBuilder, MinecraftSoundType defaultSound, Consumer<ConfigValSound> onComplete) {
        super(parBuilder, defaultSound, defaultSound, onComplete);
    }

    public static <BUILDER extends AbstractConfigChildBuilder> ConfigSoundBuilderImpl<BUILDER> create(
            BUILDER parBuilder, MinecraftSoundType defaultSound, Consumer<ConfigValSound> onComplete
    ) {
        return new ConfigSoundBuilderImpl<>(Objects.requireNonNull(parBuilder), Objects.requireNonNull(defaultSound), onComplete);
    }

    public static <BUILDER extends AbstractConfigChildBuilder> ConfigSoundBuilderImpl<BUILDER> create(
            BUILDER parBuilder, Consumer<ConfigValSound> onComplete
    ) {
        return create(parBuilder, MinecraftSoundType.create(SoundEvents.EMPTY), onComplete);
    }

    @Override public BUILDER buildSound() {
        onComplete.accept(
                new ConfigValSoundImpl(
                        defaultValue, disabledValue, null,
                        genConstraints(), genConfigure()
                )
        );
        return parBuilder;
    }
}