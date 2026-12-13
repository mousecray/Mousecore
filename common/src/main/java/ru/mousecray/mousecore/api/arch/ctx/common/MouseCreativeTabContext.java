/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.ctx.common;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

import java.util.function.Consumer;
import java.util.function.Supplier;

public interface MouseCreativeTabContext {
    ResourceLocation id(String path);

    CreativeModeTab createTab(ResourceLocation id, Consumer<CreativeModeTab.Builder> configurator);

    default CreativeModeTab createTab(ResourceLocation id, Supplier<ItemStack> icon, CreativeModeTab.DisplayItemsGenerator items) {
        return createTab(id, builder -> builder.icon(icon).displayItems(items));
    }

    CreativeModeTab registerExisting(ResourceLocation id, CreativeModeTab tab);

    boolean isRegistered(ResourceLocation id);
    boolean isRegistered(CreativeModeTab instance);
}