/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.ctx.common;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

import java.util.function.Supplier;

public interface MouseItemContext {
    ResourceLocation id(String path);

    void createItem(ResourceLocation id, Supplier<? extends Item> supplier);

    boolean isRegistered(ResourceLocation id);
    boolean isRegistered(Item instance);
}