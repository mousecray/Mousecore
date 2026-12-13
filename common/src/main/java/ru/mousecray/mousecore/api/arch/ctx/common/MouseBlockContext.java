/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.ctx.common;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;

import javax.annotation.Nullable;
import java.util.function.Function;
import java.util.function.Supplier;

public interface MouseBlockContext {
    ResourceLocation id(String path);

    <T extends Block> T createBlock(ResourceLocation id, Supplier<T> supplier);
    <T extends Block> T createBlockAndItem(ResourceLocation id, Supplier<T> supplier);
    <T extends Block> T createBlockAndItem(ResourceLocation id, Supplier<T> supplier, @Nullable Function<Block, ? extends BlockItem> factory);

    default <T extends Block> T createBlock(ResourceLocation id, T instance) {
        return createBlock(id, (Supplier<T>) () -> instance);
    }

    default <T extends Block> T createBlockAndItem(ResourceLocation id, T instance) {
        return createBlockAndItem(id, (Supplier<T>) () -> instance);
    }

    default <T extends Block> T createBlockAndItem(ResourceLocation id, T instance, @Nullable Function<Block, ? extends BlockItem> factory) {
        return createBlockAndItem(id, (Supplier<T>) () -> instance, factory);
    }

    boolean isRegistered(ResourceLocation id);
    boolean isRegistered(Block instance);
}