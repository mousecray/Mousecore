/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.event.client.screen;

import net.minecraft.client.gui.screens.Screen;
import ru.mousecray.mousecore.api.arch.event.MouseEvent;
import ru.mousecray.mousecore.api.utils.MouseSide;

public abstract class MouseScreenEvent extends MouseEvent {
    private final Screen screen;

    protected MouseScreenEvent(Screen screen) { this.screen = screen; }

    @Override public MouseSide getSide()      { return MouseSide.CLIENT; }
    public Screen getScreen()                 { return screen; }
}