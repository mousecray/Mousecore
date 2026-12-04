/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.core.config.build.val.minecraft;

import ru.mousecray.mousecore.api.anno.MethodReturnsNonnullByDefault;
import ru.mousecray.mousecore.api.config.build.par.AbstractConfigChildBuilder;
import ru.mousecray.mousecore.api.config.build.val.minecraft.ConfigBlockBuilder;
import ru.mousecray.mousecore.api.config.val.minecraft.ConfigValBlock;
import ru.mousecray.mousecore.api.customtype.values.minecraft.MinecraftBlockType;
import ru.mousecray.mousecore.core.config.build.val.base.AbstractConfigValueBuilderImpl;
import ru.mousecray.mousecore.core.config.val.minecraft.ConfigValBlockImpl;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.Objects;
import java.util.function.Consumer;

@MethodReturnsNonnullByDefault
@ParametersAreNonnullByDefault
public final class ConfigBlockBuilderImpl<BUILDER extends AbstractConfigChildBuilder>
        extends AbstractConfigValueBuilderImpl<BUILDER, ConfigValBlock, MinecraftBlockType, ConfigBlockBuilder<BUILDER>>
        implements ConfigBlockBuilder<BUILDER> {

    private ConfigBlockBuilderImpl(BUILDER parBuilder, Consumer<ConfigValBlock> onComplete) {
        super(parBuilder, MinecraftBlockType.AIR, MinecraftBlockType.AIR, onComplete);
    }

    public static <BUILDER extends AbstractConfigChildBuilder> ConfigBlockBuilderImpl<BUILDER> create(
            BUILDER parBuilder, Consumer<ConfigValBlock> onComplete
    ) {
        return new ConfigBlockBuilderImpl<>(Objects.requireNonNull(parBuilder), onComplete);
    }

    @Override public BUILDER buildBlock() {
        onComplete.accept(
                new ConfigValBlockImpl(
                        defaultValue, disabledValue, null,
                        genConstraints(), genConfigure()
                )
        );
        return parBuilder;
    }
}