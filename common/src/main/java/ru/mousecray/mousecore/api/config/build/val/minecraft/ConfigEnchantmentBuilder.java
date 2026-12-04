/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.config.build.val.minecraft;

import ru.mousecray.mousecore.api.config.build.par.AbstractConfigChildBuilder;
import ru.mousecray.mousecore.api.config.build.val.base.AbstractConfigValueBuilder;
import ru.mousecray.mousecore.api.config.val.minecraft.ConfigValEnchantment;
import ru.mousecray.mousecore.api.customtype.values.minecraft.MinecraftEnchantmentType;

public interface ConfigEnchantmentBuilder<BUILDER extends AbstractConfigChildBuilder>
        extends AbstractConfigValueBuilder<BUILDER, ConfigValEnchantment, MinecraftEnchantmentType, ConfigEnchantmentBuilder<BUILDER>> {
    BUILDER buildEnchantment();
}