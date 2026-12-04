/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.core.config.build.val.minecraft;

import ru.mousecray.mousecore.api.anno.MethodReturnsNonnullByDefault;
import ru.mousecray.mousecore.api.config.build.par.AbstractConfigChildBuilder;
import ru.mousecray.mousecore.api.config.build.val.minecraft.ConfigItemStackBuilder;
import ru.mousecray.mousecore.api.config.val.minecraft.ConfigValItemStack;
import ru.mousecray.mousecore.api.customtype.values.minecraft.MinecraftItemStackType;
import ru.mousecray.mousecore.core.config.build.val.base.AbstractConfigValueBuilderImpl;
import ru.mousecray.mousecore.core.config.val.minecraft.ConfigValItemStackImpl;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.Objects;
import java.util.function.Consumer;

@MethodReturnsNonnullByDefault
@ParametersAreNonnullByDefault
public final class ConfigItemStackBuilderImpl<BUILDER extends AbstractConfigChildBuilder>
        extends AbstractConfigValueBuilderImpl<BUILDER, ConfigValItemStack, MinecraftItemStackType, ConfigItemStackBuilder<BUILDER>>
        implements ConfigItemStackBuilder<BUILDER> {

    private ConfigItemStackBuilderImpl(BUILDER parBuilder, Consumer<ConfigValItemStack> onComplete) {
        super(parBuilder, MinecraftItemStackType.EMPTY, MinecraftItemStackType.EMPTY, onComplete);
    }

    public static <BUILDER extends AbstractConfigChildBuilder> ConfigItemStackBuilderImpl<BUILDER> create(
            BUILDER parBuilder, Consumer<ConfigValItemStack> onComplete
    ) {
        return new ConfigItemStackBuilderImpl<>(Objects.requireNonNull(parBuilder), onComplete);
    }

    @Override public BUILDER buildItemStack() {
        onComplete.accept(
                new ConfigValItemStackImpl(
                        defaultValue, disabledValue, null,
                        genConstraints(), genConfigure()
                )
        );
        return parBuilder;
    }
}