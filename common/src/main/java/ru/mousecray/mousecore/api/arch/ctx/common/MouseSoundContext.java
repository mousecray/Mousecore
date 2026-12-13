/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.ctx.common;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;

import java.util.function.Supplier;

public interface MouseSoundContext {
    ResourceLocation id(String path);

    SoundEvent createSound(ResourceLocation id, Supplier<SoundEvent> supplier);

    default SoundEvent createSound(ResourceLocation id) {
        return createSound(id, () -> SoundEvent.createVariableRangeEvent(id));
    }
    default SoundEvent createFixedRangeSound(ResourceLocation id, float range) {
        return createSound(id, () -> SoundEvent.createFixedRangeEvent(id, range));
    }
    default SoundEvent createSound(ResourceLocation id, SoundEvent instance) {
        return createSound(id, () -> instance);
    }

    boolean isRegistered(ResourceLocation id);
    boolean isRegistered(SoundEvent instance);
}