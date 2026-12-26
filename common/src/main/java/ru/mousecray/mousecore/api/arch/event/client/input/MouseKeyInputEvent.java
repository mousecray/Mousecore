/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.event.client.input;

import ru.mousecray.mousecore.api.arch.event.MouseEvent;
import ru.mousecray.mousecore.api.utils.MouseSide;

public class MouseKeyInputEvent extends MouseEvent {
    private final int key;
    private final int scanCode;
    private final int action;
    private final int modifiers;

    public MouseKeyInputEvent(int key, int scanCode, int action, int modifiers) {
        this.key = key;
        this.scanCode = scanCode;
        this.action = action;
        this.modifiers = modifiers;
    }

    @Override public MouseSide getSide() { return MouseSide.CLIENT; }

    public int getKey()                  { return key; }
    public int getScanCode()             { return scanCode; }
    public int getAction()               { return action; }
    public int getModifiers()            { return modifiers; }
}