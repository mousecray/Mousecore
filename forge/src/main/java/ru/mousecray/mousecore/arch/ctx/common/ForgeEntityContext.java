/*******************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 ******************************************************************************/

package ru.mousecray.mousecore.arch.ctx.common;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import ru.mousecray.mousecore.api.arch.ctx.common.MouseEntityContext;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

public final class ForgeEntityContext implements MouseEntityContext {
    private final String                                               modId;
    private final DeferredRegister<EntityType<?>>                      entities;
    private final Map<ResourceLocation, RegistryObject<EntityType<?>>> entityObjects = new ConcurrentHashMap<>();

    public ForgeEntityContext(String modId, IEventBus modBus) {
        this.modId = modId;
        entities = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, modId);
        entities.register(modBus);
    }

    @Override public ResourceLocation id(String path) { return ResourceLocation.fromNamespaceAndPath(modId, path); }

    @Override
    public <T extends Entity> void createEntityType(ResourceLocation id, Supplier<? extends EntityType<T>> supplier) {
        RegistryObject<EntityType<?>> obj = entities.register(id.getPath(), supplier);
        entityObjects.put(id, obj);
    }

    @Override public boolean isRegistered(ResourceLocation id) { return entityObjects.containsKey(id); }

    @Override public boolean isRegistered(EntityType<?> instance) {
        for (RegistryObject<EntityType<?>> obj : entityObjects.values()) {
            if (obj.isPresent() && obj.get() == instance) return true;
        }
        return false;
    }
}