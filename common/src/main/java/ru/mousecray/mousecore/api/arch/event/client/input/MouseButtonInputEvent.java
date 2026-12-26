/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.event.client.input;

import ru.mousecray.mousecore.api.arch.event.MouseEvent;
import ru.mousecray.mousecore.api.utils.MouseSide;

public class MouseButtonInputEvent extends MouseEvent {
    private final Phase phase;
    private final int   button;
    private final int   action;
    private final int   modifiers;

    public MouseButtonInputEvent(Phase phase, int button, int action, int modifiers) {
        this.phase = phase;
        this.button = button;
        this.action = action;
        this.modifiers = modifiers;
    }

    @Override public MouseSide getSide()    { return MouseSide.CLIENT; }

    @Override public boolean isCancelable() { return phase == Phase.PRE; }

    public Phase getPhase()                 { return phase; }
    public int getButton()                  { return button; }
    public int getAction()                  { return action; }
    public int getModifiers()               { return modifiers; }

    public enum Phase {
        PRE,
        POST
    }
}