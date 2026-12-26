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
import ru.mousecray.mousecore.api.arch.event.server.*;

public interface MouseServerEvents extends MouseEventListener {
    default void onServerStarting(MouseServerStartingEvent event)                 { }
    default void onServerStarted(MouseServerStartedEvent event)                   { }
    default void onServerStopping(MouseServerStoppingEvent event)                 { }
    default void onServerStopped(MouseServerStoppedEvent event)                   { }
    default void onServerTick(MouseServerTickEvent event)                         { }

    default void onPlayerLoggedIn(MousePlayerLoggedInEvent event)                 { }
    default void onPlayerLoggedOut(MousePlayerLoggedOutEvent event)               { }
    default void onPlayerRespawn(MousePlayerRespawnEvent event)                   { }
    default void onPlayerChangedDimension(MousePlayerChangedDimensionEvent event) { }
}