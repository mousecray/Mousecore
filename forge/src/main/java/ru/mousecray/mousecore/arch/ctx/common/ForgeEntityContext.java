/*******************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 ******************************************************************************/

// ForgeEntityContext.java
package ru.mousecray.mousecore.arch.ctx.common;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegisterEvent;
import ru.mousecray.mousecore.api.arch.ctx.common.MouseEntityContext;

import javax.annotation.Nullable;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

public final class ForgeEntityContext implements MouseEntityContext {
    private final           String                               modId;
    @Nullable private final RegisterEvent                        event;
    @Nullable private final DeferredRegister<EntityType<?>>      fallbackEntities;
    private final           Map<ResourceLocation, EntityType<?>> registeredEntities = new ConcurrentHashMap<>();

    public ForgeEntityContext(String modId, RegisterEvent event) {
        this.modId = modId;
        this.event = event;
        fallbackEntities = null;
    }

    public ForgeEntityContext(String modId, IEventBus modBus) {
        this.modId = modId;
        event = null;
        fallbackEntities = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, modId);
        fallbackEntities.register(modBus);
    }

    @Override public ResourceLocation id(String path) { return ResourceLocation.fromNamespaceAndPath(modId, path); }

    @Override
    public <T extends Entity> EntityType<T> createEntityType(ResourceLocation id, Supplier<EntityType<T>> supplier) {
        if (event != null) {
            EntityType<T> type = supplier.get();
            registeredEntities.put(id, type);
            event.register(ForgeRegistries.Keys.ENTITY_TYPES, id, () -> type);
            return type;
        }
        fallbackEntities.register(id.getPath(), supplier);
        return null;
    }

    @Override public boolean isRegistered(ResourceLocation id)    { return registeredEntities.containsKey(id); }
    @Override public boolean isRegistered(EntityType<?> instance) { return registeredEntities.containsValue(instance); }
}