/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.content;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;

import javax.annotation.Nullable;

public abstract class MouseItem extends Item {
    private final CreativeModeTab tab;

    public MouseItem(int stackSize, Rarity rarity, CreativeModeTab tab) {
        super(new Properties().stacksTo(stackSize).rarity(rarity));
        this.tab = tab;
    }

    public CreativeModeTab getCreativeTab() { return tab; }

    @Nullable
    public ResourceLocation getModelLocation(ResourceLocation itemId) {
        return ResourceLocation.fromNamespaceAndPath(itemId.getNamespace(), "item/" + itemId.getPath());
    }
}