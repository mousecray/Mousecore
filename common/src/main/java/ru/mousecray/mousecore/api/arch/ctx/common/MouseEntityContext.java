/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.ctx.common;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;

import java.util.function.Supplier;

public interface MouseEntityContext {
    ResourceLocation id(String path);

    <T extends Entity> EntityType<T> createEntityType(ResourceLocation id, Supplier<EntityType<T>> supplier);

    default <T extends Entity> EntityType<T> createEntityType(ResourceLocation id, EntityType<T> instance) {
        return createEntityType(id, () -> instance);
    }

    boolean isRegistered(ResourceLocation id);
    boolean isRegistered(EntityType<?> instance);
}