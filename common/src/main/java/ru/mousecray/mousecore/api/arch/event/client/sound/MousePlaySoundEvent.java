/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.event.client.sound;

import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundEngine;
import ru.mousecray.mousecore.api.arch.event.MouseEvent;
import ru.mousecray.mousecore.api.utils.MouseSide;

import javax.annotation.Nullable;

public class MousePlaySoundEvent extends MouseEvent {
    private final     SoundEngine   engine;
    private final     String        name;
    private final     SoundInstance originalSound;
    @Nullable private SoundInstance sound;

    public MousePlaySoundEvent(SoundEngine engine, String name, @Nullable SoundInstance originalSound) {
        this.engine = engine;
        this.name = name;
        this.originalSound = originalSound;
        sound = originalSound;
    }

    @Override public MouseSide getSide()                { return MouseSide.CLIENT; }

    public SoundEngine getEngine()                      { return engine; }
    public String getName()                             { return name; }
    public SoundInstance getOriginalSound()             { return originalSound; }
    @Nullable public SoundInstance getSound()           { return sound; }
    public void setSound(@Nullable SoundInstance sound) { this.sound = sound; }
}