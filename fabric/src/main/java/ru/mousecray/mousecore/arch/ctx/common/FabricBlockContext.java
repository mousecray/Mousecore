/*******************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 ******************************************************************************/

package ru.mousecray.mousecore.arch.ctx.common;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import ru.mousecray.mousecore.api.arch.content.MouseBlock;
import ru.mousecray.mousecore.api.arch.ctx.common.MouseBlockContext;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.function.Supplier;

public final class FabricBlockContext implements MouseBlockContext {
    private final String                       modId;
    private final Map<ResourceLocation, Block> registeredBlocks = new ConcurrentHashMap<>();

    public FabricBlockContext(String modId)           { this.modId = modId; }

    @Override public ResourceLocation id(String path) { return new ResourceLocation(modId, path); }

    @Override
    public void createBlock(ResourceLocation id, Supplier<? extends Block> supplier) {
        Block block = supplier.get();
        registeredBlocks.put(id, block);
        Registry.register(BuiltInRegistries.BLOCK, id, block);
    }

    @Override
    public void createBlockAndItem(ResourceLocation id, Supplier<? extends Block> supplier) {
        createBlockAndItem(id, supplier, null);
    }

    @Override
    public void createBlockAndItem(ResourceLocation id, Supplier<? extends Block> supplier, Function<Block, ? extends BlockItem> factory) {
        Block block = supplier.get();
        registeredBlocks.put(id, block);
        Registry.register(BuiltInRegistries.BLOCK, id, block);

        BlockItem item = factory != null ? factory.apply(block)
                : block instanceof MouseBlock mb ? mb.createBlockItem()
                : new BlockItem(block, new Item.Properties());
        Registry.register(BuiltInRegistries.ITEM, id, item);
    }

    @Override public boolean isRegistered(ResourceLocation id) { return registeredBlocks.containsKey(id); }
    @Override public boolean isRegistered(Block instance)      { return registeredBlocks.containsValue(instance); }
}