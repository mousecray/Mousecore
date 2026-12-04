/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.core.config.build.val.minecraft;

import ru.mousecray.mousecore.api.anno.MethodReturnsNonnullByDefault;
import ru.mousecray.mousecore.api.config.build.par.AbstractConfigChildBuilder;
import ru.mousecray.mousecore.api.config.build.val.minecraft.ConfigEnchantmentBuilder;
import ru.mousecray.mousecore.api.config.val.minecraft.ConfigValEnchantment;
import ru.mousecray.mousecore.api.customtype.values.minecraft.MinecraftEnchantmentType;
import ru.mousecray.mousecore.core.config.build.val.base.AbstractConfigValueBuilderImpl;
import ru.mousecray.mousecore.core.config.val.minecraft.ConfigValEnchantmentImpl;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.Objects;
import java.util.function.Consumer;

@MethodReturnsNonnullByDefault
@ParametersAreNonnullByDefault
public final class ConfigEnchantmentBuilderImpl<BUILDER extends AbstractConfigChildBuilder>
        extends AbstractConfigValueBuilderImpl<BUILDER, ConfigValEnchantment, MinecraftEnchantmentType, ConfigEnchantmentBuilder<BUILDER>>
        implements ConfigEnchantmentBuilder<BUILDER> {

    private ConfigEnchantmentBuilderImpl(BUILDER parBuilder, Consumer<ConfigValEnchantment> onComplete) {
        super(parBuilder, MinecraftEnchantmentType.UNBREAKING, MinecraftEnchantmentType.UNBREAKING, onComplete);
    }

    public static <BUILDER extends AbstractConfigChildBuilder> ConfigEnchantmentBuilderImpl<BUILDER> create(
            BUILDER parBuilder, Consumer<ConfigValEnchantment> onComplete
    ) {
        return new ConfigEnchantmentBuilderImpl<>(Objects.requireNonNull(parBuilder), onComplete);
    }

    @Override public BUILDER buildEnchantment() {
        onComplete.accept(
                new ConfigValEnchantmentImpl(
                        defaultValue, disabledValue, null,
                        genConstraints(), genConfigure()
                )
        );
        return parBuilder;
    }
}