/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.arch.ctx.common;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegisterEvent;
import ru.mousecray.mousecore.api.arch.ctx.common.MouseEffectContext;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import java.util.function.Supplier;

public final class ForgeEffectContext implements MouseEffectContext {
    private final           String                           modId;
    @Nullable private final RegisterEvent                    event;
    @Nullable private final List<Consumer<RegisterEvent>>    pendingPotions;
    @Nullable private final DeferredRegister<MobEffect>      fallbackEffects;
    @Nullable private final DeferredRegister<Potion>         fallbackPotions;
    private final           Map<ResourceLocation, MobEffect> registeredEffects = new ConcurrentHashMap<>();
    private final           Map<ResourceLocation, Potion>    registeredPotions = new ConcurrentHashMap<>();

    public ForgeEffectContext(String modId, @Nullable RegisterEvent event, @Nullable List<Consumer<RegisterEvent>> pendingPotions) {
        this.modId = modId;
        this.event = event;
        this.pendingPotions = pendingPotions;
        fallbackEffects = null;
        fallbackPotions = null;
    }

    public ForgeEffectContext(String modId, IEventBus modBus) {
        this.modId = modId;
        event = null;
        pendingPotions = null;
        fallbackEffects = DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, modId);
        fallbackPotions = DeferredRegister.create(ForgeRegistries.POTIONS, modId);
        fallbackEffects.register(modBus);
        fallbackPotions.register(modBus);
    }

    @Override public ResourceLocation id(String path) { return ResourceLocation.fromNamespaceAndPath(modId, path); }

    @Override
    public <T extends MobEffect> T createEffect(ResourceLocation id, Supplier<T> supplier) {
        if (event != null) {
            T effect = supplier.get();
            registeredEffects.put(id, effect);
            event.register(ForgeRegistries.Keys.MOB_EFFECTS, id, () -> effect);
            return effect;
        }
        fallbackEffects.register(id.getPath(), supplier);
        return null;
    }

    @Override
    public <T extends Potion> T createPotion(ResourceLocation id, Supplier<T> supplier) {
        if (pendingPotions != null) {
            T potion = supplier.get();
            registeredPotions.put(id, potion);
            pendingPotions.add(e -> e.register(ForgeRegistries.Keys.POTIONS, id, () -> potion));
            return potion;
        }
        fallbackPotions.register(id.getPath(), supplier);
        return null;
    }

    @Override public boolean isEffectRegistered(ResourceLocation id) { return registeredEffects.containsKey(id); }
    @Override public boolean isEffectRegistered(MobEffect instance)  { return registeredEffects.containsValue(instance); }
    @Override public boolean isPotionRegistered(ResourceLocation id) { return registeredPotions.containsKey(id); }
    @Override public boolean isPotionRegistered(Potion instance)     { return registeredPotions.containsValue(instance); }
}