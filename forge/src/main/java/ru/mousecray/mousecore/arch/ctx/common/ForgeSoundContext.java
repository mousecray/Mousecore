/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.arch.ctx.common;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegisterEvent;
import ru.mousecray.mousecore.api.arch.ctx.common.MouseSoundContext;

import javax.annotation.Nullable;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

public final class ForgeSoundContext implements MouseSoundContext {
    private final           String                            modId;
    @Nullable private final RegisterEvent                     event;
    @Nullable private final DeferredRegister<SoundEvent>      fallback;
    private final           Map<ResourceLocation, SoundEvent> registered = new ConcurrentHashMap<>();

    public ForgeSoundContext(String modId, @Nullable RegisterEvent event) {
        this.modId = modId;
        this.event = event;
        fallback = null;
    }

    public ForgeSoundContext(String modId, IEventBus modBus) {
        this.modId = modId;
        event = null;
        fallback = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, modId);
        fallback.register(modBus);
    }

    @Override public ResourceLocation id(String path) { return ResourceLocation.fromNamespaceAndPath(modId, path); }

    @Override
    public SoundEvent createSound(ResourceLocation id, Supplier<SoundEvent> supplier) {
        if (event != null) {
            SoundEvent sound = supplier.get();
            registered.put(id, sound);
            event.register(ForgeRegistries.Keys.SOUND_EVENTS, id, () -> sound);
            return sound;
        }
        fallback.register(id.getPath(), supplier);
        return null;
    }

    @Override public boolean isRegistered(ResourceLocation id) { return registered.containsKey(id); }
    @Override public boolean isRegistered(SoundEvent instance) { return registered.containsValue(instance); }
}