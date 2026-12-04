/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.config.build.val.minecraft;

import ru.mousecray.mousecore.api.config.build.par.AbstractConfigChildBuilder;
import ru.mousecray.mousecore.api.config.build.val.base.AbstractConfigValueBuilder;
import ru.mousecray.mousecore.api.config.val.minecraft.ConfigValItemStack;
import ru.mousecray.mousecore.api.customtype.values.minecraft.MinecraftItemStackType;

public interface ConfigItemStackBuilder<BUILDER extends AbstractConfigChildBuilder>
        extends AbstractConfigValueBuilder<BUILDER, ConfigValItemStack, MinecraftItemStackType, ConfigItemStackBuilder<BUILDER>> {
    BUILDER buildItemStack();
}