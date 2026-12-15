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
import net.minecraftforge.registries.RegisterEvent;
import ru.mousecray.mousecore.api.arch.content.MouseBlock;
import ru.mousecray.mousecore.api.arch.ctx.common.MouseBlockContext;
import ru.mousecray.mousecore.core.arch.content.MouseTabManager;

import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

@ParametersAreNonnullByDefault
public final class ForgeBlockContext implements MouseBlockContext {
    private final String                        modId;
    @Nullable
    private final RegisterEvent                 event;
    @Nullable
    private final List<Consumer<RegisterEvent>> pendingItemQueue;
    private final Map<ResourceLocation, Block>  registeredBlocks = new ConcurrentHashMap<>();

    @Nullable
    private final DeferredRegister<Block> fallbackBlocks;
    @Nullable
    private final DeferredRegister<Item>  fallbackItems;

    public ForgeBlockContext(String modId, RegisterEvent event, List<Consumer<RegisterEvent>> pendingItemQueue) {
        this.modId = modId;
        this.event = event;
        this.pendingItemQueue = pendingItemQueue;
        fallbackBlocks = null;
        fallbackItems = null;
    }

    public ForgeBlockContext(String modId, IEventBus modBus) {
        this.modId = modId;
        event = null;
        pendingItemQueue = null;
        fallbackBlocks = DeferredRegister.create(ForgeRegistries.BLOCKS, modId);
        fallbackItems = DeferredRegister.create(ForgeRegistries.ITEMS, modId);
        fallbackBlocks.register(modBus);
        fallbackItems.register(modBus);
    }

    @Override
    public ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(modId, path);
    }

    @Override
    public <T extends Block> T createBlock(ResourceLocation id, Supplier<T> supplier) {
        if (event != null) {
            T block = supplier.get();
            registeredBlocks.put(id, block);
            event.register(ForgeRegistries.Keys.BLOCKS, id, () -> block);
            return block;
        }
        fallbackBlocks.register(id.getPath(), supplier);
        return null;
    }

    @Override
    public <T extends Block> T createBlockAndItem(ResourceLocation id, Supplier<T> supplier) {
        return createBlockAndItem(id, supplier, null);
    }

    @Override
    public <T extends Block> T createBlockAndItem(ResourceLocation id, Supplier<T> supplier, @Nullable Function<Block, ? extends BlockItem> factory) {
        if (event != null && pendingItemQueue != null) {
            T block = supplier.get();
            registeredBlocks.put(id, block);
            event.register(ForgeRegistries.Keys.BLOCKS, id, () -> block);

            pendingItemQueue.add(itemEvent -> {
                BlockItem item = factory != null ? factory.apply(block)
                        : block instanceof MouseBlock mb ? mb.createBlockItem()
                        : new BlockItem(block, new Item.Properties());
                itemEvent.register(ForgeRegistries.Keys.ITEMS, id, () -> item);
                MouseTabManager.trackBlock(block, item);
            });
            return block;
        }
        var regObj = fallbackBlocks.register(id.getPath(), supplier);
        fallbackItems.register(id.getPath(), () -> {
            Block b = regObj.get();
            BlockItem item = factory != null ? factory.apply(b)
                    : b instanceof MouseBlock mb ? mb.createBlockItem()
                    : new BlockItem(b, new Item.Properties());
            MouseTabManager.trackBlock(b, item);
            return item;
        });
        return null;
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