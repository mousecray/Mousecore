/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.event.client.screen;

import net.minecraft.client.gui.screens.Screen;
import ru.mousecray.mousecore.api.arch.event.client.input.MouseButtonInputEvent;

public class MouseScreenKeyPressedEvent extends MouseScreenEvent {
    private final MouseButtonInputEvent.Phase phase;
    private final int                         keyCode;
    private final int                         scanCode;
    private final int                         modifiers;

    public MouseScreenKeyPressedEvent(Screen screen, MouseButtonInputEvent.Phase phase, int keyCode, int scanCode, int modifiers) {
        super(screen);
        this.phase = phase;
        this.keyCode = keyCode;
        this.scanCode = scanCode;
        this.modifiers = modifiers;
    }

    @Override public boolean isCancelable()       { return phase == MouseButtonInputEvent.Phase.PRE; }

    public MouseButtonInputEvent.Phase getPhase() { return phase; }

    public int getKeyCode()                       { return keyCode; }
    public int getScanCode()                      { return scanCode; }
    public int getModifiers()                     { return modifiers; }
}