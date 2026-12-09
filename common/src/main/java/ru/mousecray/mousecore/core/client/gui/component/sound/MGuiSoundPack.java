/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.core.client.gui.component.sound;

import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;

import javax.annotation.Nullable;

public class MGuiSoundPack {
    public static MGuiSoundPack EMPTY() { return new MGuiSoundPack(new Object2ObjectArrayMap<>()); }

    public static MGuiSoundPack CONTROL_SIMPLE() {
        return Builder.create().addSound(MSoundSourceType.PRESS, SoundEvents.UI_BUTTON_CLICK.value()).build();
    }

    private final Object2ObjectMap<MSoundSourceType, SoundEvent> sounds;

    private MGuiSoundPack(Object2ObjectMap<MSoundSourceType, SoundEvent> sounds) { this.sounds = sounds; }

    @Nullable public SoundEvent getSound(MSoundSourceType sourceType)            { return sounds.get(sourceType); }

    public static class Builder {
        private final Object2ObjectMap<MSoundSourceType, SoundEvent> sounds = new Object2ObjectArrayMap<>();

        private Builder()                            { }

        public static MGuiSoundPack.Builder create() { return new MGuiSoundPack.Builder(); }

        public MGuiSoundPack.Builder addSound(MSoundSourceType sourceType, SoundEvent sound) {
            sounds.put(sourceType, sound);
            return this;
        }

        public MGuiSoundPack build() { return new MGuiSoundPack(sounds); }
    }
}