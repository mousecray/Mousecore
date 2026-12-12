/*******************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 ******************************************************************************/

package ru.mousecray.mousecore.arch.ctx.common;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import ru.mousecray.mousecore.api.arch.ctx.common.MouseItemContext;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

public final class FabricItemContext implements MouseItemContext {
    private final String                      modId;
    private final Map<ResourceLocation, Item> registeredItems = new ConcurrentHashMap<>();

    public FabricItemContext(String modId)            { this.modId = modId; }

    @Override public ResourceLocation id(String path) { return new ResourceLocation(modId, path); }

    @Override
    public void createItem(ResourceLocation id, Supplier<? extends Item> supplier) {
        Item item = supplier.get();
        registeredItems.put(id, item);
        Registry.register(BuiltInRegistries.ITEM, id, item);
    }

    @Override public boolean isRegistered(ResourceLocation id) { return registeredItems.containsKey(id); }
    @Override public boolean isRegistered(Item instance)       { return registeredItems.containsValue(instance); }
}