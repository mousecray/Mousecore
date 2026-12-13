/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.core.arch.load;

import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageType;
import ru.mousecray.mousecore.api.arch.ctx.common.MouseDamageContext;
import ru.mousecray.mousecore.api.arch.utils.MouseDamageSources;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

public final class MouseDamageContextImpl implements MouseDamageContext {
    private final String                                         modId;
    private final Map<ResourceLocation, DamageType>              registeredTypes = new ConcurrentHashMap<>();
    private final Map<ResourceLocation, ResourceKey<DamageType>> registeredKeys  = new ConcurrentHashMap<>();

    public MouseDamageContextImpl(String modId)       { this.modId = modId; }

    @Override public ResourceLocation id(String path) { return ResourceLocation.fromNamespaceAndPath(modId, path); }

    @Override
    public DamageType createDamageType(ResourceLocation id, Supplier<DamageType> supplier) {
        DamageType              type = supplier.get();
        ResourceKey<DamageType> key  = MouseDamageSources.key(id);
        registeredTypes.put(id, type);
        registeredKeys.put(id, key);
        MouseDamageSources.bind(type, key);
        return type;
    }

    @Override
    public ResourceKey<DamageType> createKey(ResourceLocation id) {
        ResourceKey<DamageType> key = MouseDamageSources.key(id);
        registeredKeys.put(id, key);
        return key;
    }

    @Override public boolean isRegistered(ResourceLocation id) { return registeredKeys.containsKey(id) || registeredTypes.containsKey(id); }
    @Override public boolean isRegistered(DamageType instance) { return registeredTypes.containsValue(instance); }
}