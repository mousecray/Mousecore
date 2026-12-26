/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.event.client.screen;

import net.minecraft.client.gui.screens.Screen;

public class MouseScreenClosingEvent extends MouseScreenEvent {
    public MouseScreenClosingEvent(Screen screen) { super(screen); }
}