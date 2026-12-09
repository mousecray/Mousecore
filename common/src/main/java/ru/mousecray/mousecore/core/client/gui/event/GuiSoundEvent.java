/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.core.client.gui.event;

import net.minecraft.client.sounds.SoundManager;
import net.minecraft.sounds.SoundEvent;
import ru.mousecray.mousecore.api.anno.MethodReturnsNonnullByDefault;
import ru.mousecray.mousecore.core.client.gui.MGuiElement;
import ru.mousecray.mousecore.core.client.gui.component.sound.MSoundSourceType;

import javax.annotation.ParametersAreNonnullByDefault;

@MethodReturnsNonnullByDefault
@ParametersAreNonnullByDefault
public class GuiSoundEvent<T extends MGuiElement<T>> extends GuiEvent<T> {
    private SoundEvent       sound;
    private MSoundSourceType source;
    private SoundManager     handler;

    void setSource(MSoundSourceType source) { this.source = source; }
    void setSound(SoundEvent sound)         { this.sound = sound; }
    void setHandler(SoundManager handler)   { this.handler = handler; }
    public MSoundSourceType getSource()     { return source; }
    public SoundEvent getSound()            { return sound; }
    public SoundManager getHandler()        { return handler; }
}