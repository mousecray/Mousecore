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
import ru.mousecray.mousecore.core.arch.content.MouseTabManager;

import javax.annotation.Nullable;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.function.Supplier;

public final class FabricBlockContext implements MouseBlockContext {
    private final String                       modId;
    private final Map<ResourceLocation, Block> registeredBlocks = new ConcurrentHashMap<>();

    public FabricBlockContext(String modId) {
        this.modId = modId;
    }

    @Override
    public ResourceLocation id(String path) {
        return new ResourceLocation(modId, path);
    }

    @Override
    public <T extends Block> T createBlock(ResourceLocation id, Supplier<T> supplier) {
        T block = supplier.get();
        registeredBlocks.put(id, block);
        Registry.register(BuiltInRegistries.BLOCK, id, block);
        return block;
    }

    @Override
    public <T extends Block> T createBlockAndItem(ResourceLocation id, Supplier<T> supplier) {
        return createBlockAndItem(id, supplier, null);
    }

    @Override
    public <T extends Block> T createBlockAndItem(ResourceLocation id, Supplier<T> supplier, @Nullable Function<Block, ? extends BlockItem> factory) {
        T block = supplier.get();
        registeredBlocks.put(id, block);
        Registry.register(BuiltInRegistries.BLOCK, id, block);

        BlockItem item = factory != null ? factory.apply(block)
                : block instanceof MouseBlock mb ? mb.createBlockItem()
                : new BlockItem(block, new Item.Properties());
        Registry.register(BuiltInRegistries.ITEM, id, item);
        MouseTabManager.trackBlock(block, item);
        return block;
    }

    @Override
    public boolean isRegistered(ResourceLocation id) {
        return registeredBlocks.containsKey(id);
    }

    @Override
    public boolean isRegistered(Block instance) {
        return registeredBlocks.containsValue(instance);
    }
}