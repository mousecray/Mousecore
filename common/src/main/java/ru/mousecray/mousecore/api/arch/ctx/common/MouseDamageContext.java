/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.ctx.common;

import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageType;

import java.util.function.Supplier;

public interface MouseDamageContext {
    ResourceLocation id(String path);

    DamageType createDamageType(ResourceLocation id, Supplier<DamageType> supplier);
    default DamageType createDamageType(ResourceLocation id, DamageType instance) { return createDamageType(id, () -> instance); }

    ResourceKey<DamageType> createKey(ResourceLocation id);

    boolean isRegistered(ResourceLocation id);
    boolean isRegistered(DamageType instance);
}