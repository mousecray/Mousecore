/*******************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 ******************************************************************************/

package ru.mousecray.mousecore.arch.ctx.common;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import ru.mousecray.mousecore.api.arch.content.MouseBlock;
import ru.mousecray.mousecore.api.arch.ctx.common.MouseBlockContext;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.function.Supplier;

public final class ForgeBlockContext implements MouseBlockContext {
    private final String                                       modId;
    private final DeferredRegister<Block>                      blocks;
    private final DeferredRegister<Item>                       items;
    private final Map<ResourceLocation, RegistryObject<Block>> blockObjects = new ConcurrentHashMap<>();

    public ForgeBlockContext(String modId, IEventBus modBus) {
        this.modId = modId;
        blocks = DeferredRegister.create(ForgeRegistries.BLOCKS, modId);
        items = DeferredRegister.create(ForgeRegistries.ITEMS, modId);
        blocks.register(modBus);
        items.register(modBus);
    }

    @Override public ResourceLocation id(String path) { return ResourceLocation.fromNamespaceAndPath(modId, path); }

    @Override
    public void createBlock(ResourceLocation id, Supplier<? extends Block> supplier) {
        RegistryObject<Block> obj = blocks.register(id.getPath(), supplier);
        blockObjects.put(id, obj);
    }

    @Override
    public void createBlockAndItem(ResourceLocation id, Supplier<? extends Block> supplier) {
        createBlockAndItem(id, supplier, null);
    }

    @Override
    public void createBlockAndItem(ResourceLocation id,
                                   Supplier<? extends Block> supplier,
                                   Function<Block, ? extends BlockItem> factory) {
        RegistryObject<Block> obj = blocks.register(id.getPath(), supplier);
        blockObjects.put(id, obj);

        items.register(id.getPath(), () -> {
            Block block = obj.get();
            if (factory != null) return factory.apply(block);
            return block instanceof MouseBlock mb ? mb.createBlockItem()
                    : new BlockItem(block, new Item.Properties());
        });
    }

    @Override public boolean isRegistered(ResourceLocation id) { return blockObjects.containsKey(id); }

    @Override
    public boolean isRegistered(Block instance) {
        for (RegistryObject<Block> obj : blockObjects.values()) if (obj.isPresent() && obj.get() == instance) return true;
        return false;
    }
}