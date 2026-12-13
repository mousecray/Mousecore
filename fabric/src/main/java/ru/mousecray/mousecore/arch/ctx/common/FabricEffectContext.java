/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.arch.ctx.common;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.item.alchemy.Potion;
import ru.mousecray.mousecore.api.arch.ctx.common.MouseEffectContext;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

public final class FabricEffectContext implements MouseEffectContext {
    private final String                           modId;
    private final Map<ResourceLocation, MobEffect> registeredEffects = new ConcurrentHashMap<>();
    private final Map<ResourceLocation, Potion>    registeredPotions = new ConcurrentHashMap<>();

    public FabricEffectContext(String modId)          { this.modId = modId; }

    @Override public ResourceLocation id(String path) { return new ResourceLocation(modId, path); }

    @Override
    public <T extends MobEffect> T createEffect(ResourceLocation id, Supplier<T> supplier) {
        T effect = supplier.get();
        registeredEffects.put(id, effect);
        Registry.register(BuiltInRegistries.MOB_EFFECT, id, effect);
        return effect;
    }

    @Override
    public <T extends Potion> T createPotion(ResourceLocation id, Supplier<T> supplier) {
        T potion = supplier.get();
        registeredPotions.put(id, potion);
        Registry.register(BuiltInRegistries.POTION, id, potion);
        return potion;
    }

    @Override public boolean isEffectRegistered(ResourceLocation id) { return registeredEffects.containsKey(id); }
    @Override public boolean isEffectRegistered(MobEffect instance)  { return registeredEffects.containsValue(instance); }
    @Override public boolean isPotionRegistered(ResourceLocation id) { return registeredPotions.containsKey(id); }
    @Override public boolean isPotionRegistered(Potion instance)     { return registeredPotions.containsValue(instance); }
}