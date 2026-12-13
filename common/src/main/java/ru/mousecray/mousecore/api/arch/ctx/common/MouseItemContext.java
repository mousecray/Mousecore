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

    <T extends Item> T createItem(ResourceLocation id, Supplier<T> supplier);

    default <T extends Item> T createItem(ResourceLocation id, T instance) {
        return createItem(id, (Supplier<T>) () -> instance);
    }

    boolean isRegistered(ResourceLocation id);
    boolean isRegistered(Item instance);
}