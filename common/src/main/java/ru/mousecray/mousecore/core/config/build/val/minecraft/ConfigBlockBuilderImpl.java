/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.core.config.build.val.minecraft;

import ru.mousecray.mousecore.api.anno.MethodReturnsNonnullByDefault;
import ru.mousecray.mousecore.api.config.val.minecraft.ConfigValBlock;
import ru.mousecray.mousecore.api.customtype.values.minecraft.MinecraftBlockType;
import ru.mousecray.mousecore.core.config.build.par.AbstractConfigChildBuilderImpl;
import ru.mousecray.mousecore.core.config.build.val.base.AbstractConfigValueBuilderImpl;
import ru.mousecray.mousecore.core.config.val.minecraft.ConfigValBlockImpl;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.Objects;
import java.util.function.Consumer;

@MethodReturnsNonnullByDefault
@ParametersAreNonnullByDefault
public final class ConfigBlockBuilderImpl<BUILDER extends AbstractConfigChildBuilderImpl>
        extends AbstractConfigValueBuilderImpl<BUILDER, ConfigValBlock, MinecraftBlockType, ConfigBlockBuilderImpl<BUILDER>> {

    private ConfigBlockBuilderImpl(BUILDER parBuilder, Consumer<ConfigValBlock> onComplete) {
        super(parBuilder, MinecraftBlockType.AIR, MinecraftBlockType.AIR, onComplete);
    }

    public static <BUILDER extends AbstractConfigChildBuilderImpl> ConfigBlockBuilderImpl<BUILDER> create(
            BUILDER parBuilder, Consumer<ConfigValBlock> onComplete
    ) {
        return new ConfigBlockBuilderImpl<>(Objects.requireNonNull(parBuilder), onComplete);
    }

    public BUILDER buildBlock() {
        onComplete.accept(
                new ConfigValBlockImpl(
                        defaultValue, disabledValue, null,
                        genConstraints(), genConfigure()
                )
        );
        return parBuilder;
    }
}