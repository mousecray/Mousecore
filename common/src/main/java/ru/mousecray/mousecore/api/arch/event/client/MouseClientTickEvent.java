/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.event.client;

import ru.mousecray.mousecore.api.arch.event.MouseEvent;
import ru.mousecray.mousecore.api.arch.event.entity.player.MousePlayerTickEvent;
import ru.mousecray.mousecore.api.utils.MouseSide;

public class MouseClientTickEvent extends MouseEvent {
    private final MousePlayerTickEvent.Phase phase;

    public MouseClientTickEvent(MousePlayerTickEvent.Phase phase) { this.phase = phase; }

    @Override public MouseSide getSide()                          { return MouseSide.CLIENT; }
    public MousePlayerTickEvent.Phase getPhase()                  { return phase; }
}