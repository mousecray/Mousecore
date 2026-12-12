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

import java.util.function.Function;
import java.util.function.Supplier;

public interface MouseBlockContext {
    ResourceLocation id(String path);

    void createBlock(ResourceLocation id, Supplier<? extends Block> supplier);
    void createBlockAndItem(ResourceLocation id, Supplier<? extends Block> supplier);
    void createBlockAndItem(ResourceLocation id, Supplier<? extends Block> supplier, Function<Block, ? extends BlockItem> factory);

    boolean isRegistered(ResourceLocation id);
    boolean isRegistered(Block instance);
}