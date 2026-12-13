/*******************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 ******************************************************************************/

package ru.mousecray.mousecore.arch.ctx.common;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import ru.mousecray.mousecore.api.arch.ctx.common.MouseEntityContext;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

public final class FabricEntityContext implements MouseEntityContext {
    private final String                               modId;
    private final Map<ResourceLocation, EntityType<?>> registeredEntities = new ConcurrentHashMap<>();

    public FabricEntityContext(String modId)          { this.modId = modId; }

    @Override public ResourceLocation id(String path) { return new ResourceLocation(modId, path); }

    @Override
    public <T extends Entity> EntityType<T> createEntityType(ResourceLocation id, Supplier<EntityType<T>> supplier) {
        EntityType<T> type = supplier.get();
        registeredEntities.put(id, type);
        Registry.register(BuiltInRegistries.ENTITY_TYPE, id, type);
        return type;
    }

    @Override public boolean isRegistered(ResourceLocation id)    { return registeredEntities.containsKey(id); }
    @Override public boolean isRegistered(EntityType<?> instance) { return registeredEntities.containsValue(instance); }
}