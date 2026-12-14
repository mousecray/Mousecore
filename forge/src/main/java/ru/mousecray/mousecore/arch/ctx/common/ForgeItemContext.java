/*******************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 ******************************************************************************/

package ru.mousecray.mousecore.arch.ctx.common;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegisterEvent;
import ru.mousecray.mousecore.api.arch.ctx.common.MouseItemContext;
import ru.mousecray.mousecore.core.arch.content.MouseTabManager;

import javax.annotation.Nullable;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

public final class ForgeItemContext implements MouseItemContext {
    private final String                      modId;
    @Nullable
    private final RegisterEvent               event;
    @Nullable
    private final DeferredRegister<Item>      fallbackItems;
    private final Map<ResourceLocation, Item> registeredItems = new ConcurrentHashMap<>();

    public ForgeItemContext(String modId, RegisterEvent event) {
        this.modId = modId;
        this.event = event;
        fallbackItems = null;
    }

    public ForgeItemContext(String modId, IEventBus modBus) {
        this.modId = modId;
        event = null;
        fallbackItems = DeferredRegister.create(ForgeRegistries.ITEMS, modId);
        fallbackItems.register(modBus);
    }

    @Override
    public ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(modId, path);
    }

    @Override
    public <T extends Item> T createItem(ResourceLocation id, Supplier<T> supplier) {
        if (event != null) {
            T item = supplier.get();
            registeredItems.put(id, item);
            event.register(ForgeRegistries.Keys.ITEMS, id, () -> item);
            MouseTabManager.trackItem(item);
            return item;
        }
        fallbackItems.register(id.getPath(), () -> {
            T item = supplier.get();
            MouseTabManager.trackItem(item);
            return item;
        });
        return null;
    }

    @Override
    public boolean isRegistered(ResourceLocation id) {
        return registeredItems.containsKey(id);
    }

    @Override
    public boolean isRegistered(Item instance) {
        return registeredItems.containsValue(instance);
    }
}