/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.content;

import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class MouseCreativeTab extends CreativeModeTab {
    protected MouseCreativeTab(Item icon) {
        super(builder().icon(() -> new ItemStack(icon)));
    }
}