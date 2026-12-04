/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.config.build.val.minecraft;

import ru.mousecray.mousecore.api.config.build.par.AbstractConfigChildBuilder;
import ru.mousecray.mousecore.api.config.build.val.base.AbstractConfigValueBuilder;
import ru.mousecray.mousecore.api.config.val.minecraft.ConfigValItem;
import ru.mousecray.mousecore.api.customtype.values.minecraft.MinecraftItemType;

public interface ConfigItemBuilder<BUILDER extends AbstractConfigChildBuilder>
        extends AbstractConfigValueBuilder<BUILDER, ConfigValItem, MinecraftItemType, ConfigItemBuilder<BUILDER>> {
    BUILDER buildItem();
}