/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.event;

import ru.mousecray.mousecore.api.arch.event.entity.player.MousePlayerChangedDimensionEvent;
import ru.mousecray.mousecore.api.arch.event.entity.player.MousePlayerLoggedInEvent;
import ru.mousecray.mousecore.api.arch.event.entity.player.MousePlayerLoggedOutEvent;
import ru.mousecray.mousecore.api.arch.event.entity.player.MousePlayerRespawnEvent;

public interface MouseServerEvents extends MouseEventListener {
    default void onPlayerLoggedIn(MousePlayerLoggedInEvent event)                 { }
    default void onPlayerLoggedOut(MousePlayerLoggedOutEvent event)               { }
    default void onPlayerRespawn(MousePlayerRespawnEvent event)                   { }
    default void onPlayerChangedDimension(MousePlayerChangedDimensionEvent event) { }
}