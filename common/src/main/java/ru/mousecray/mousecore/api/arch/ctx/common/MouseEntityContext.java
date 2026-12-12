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


    <T extends Entity> void createEntityType(ResourceLocation id, Supplier<? extends EntityType<T>> supplier);

    boolean isRegistered(ResourceLocation id);
    boolean isRegistered(EntityType<?> instance);
}