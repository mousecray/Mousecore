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
import net.minecraftforge.registries.RegistryObject;
import ru.mousecray.mousecore.api.arch.ctx.common.MouseItemContext;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

public final class ForgeItemContext implements MouseItemContext {
    private final String                                      modId;
    private final DeferredRegister<Item>                      items;
    private final Map<ResourceLocation, RegistryObject<Item>> itemObjects = new ConcurrentHashMap<>();

    public ForgeItemContext(String modId, IEventBus modBus) {
        this.modId = modId;
        items = DeferredRegister.create(ForgeRegistries.ITEMS, modId);
        items.register(modBus);
    }

    @Override public ResourceLocation id(String path) { return ResourceLocation.fromNamespaceAndPath(modId, path); }

    @Override
    public void createItem(ResourceLocation id, Supplier<? extends Item> supplier) {
        RegistryObject<Item> obj = items.register(id.getPath(), supplier);
        itemObjects.put(id, obj);
    }

    @Override public boolean isRegistered(ResourceLocation id) { return itemObjects.containsKey(id); }

    @Override
    public boolean isRegistered(Item instance) {
        for (RegistryObject<Item> obj : itemObjects.values()) if (obj.isPresent() && obj.get() == instance) return true;
        return false;
    }
}