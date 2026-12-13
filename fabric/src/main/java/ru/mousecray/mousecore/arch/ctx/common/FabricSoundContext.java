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
import net.minecraft.sounds.SoundEvent;
import ru.mousecray.mousecore.api.arch.ctx.common.MouseSoundContext;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

public final class FabricSoundContext implements MouseSoundContext {
    private final String                            modId;
    private final Map<ResourceLocation, SoundEvent> registered = new ConcurrentHashMap<>();

    public FabricSoundContext(String modId)           { this.modId = modId; }

    @Override public ResourceLocation id(String path) { return new ResourceLocation(modId, path); }

    @Override
    public SoundEvent createSound(ResourceLocation id, Supplier<SoundEvent> supplier) {
        SoundEvent sound = supplier.get();
        registered.put(id, sound);
        Registry.register(BuiltInRegistries.SOUND_EVENT, id, sound);
        return sound;
    }

    @Override public boolean isRegistered(ResourceLocation id) { return registered.containsKey(id); }
    @Override public boolean isRegistered(SoundEvent instance) { return registered.containsValue(instance); }
}