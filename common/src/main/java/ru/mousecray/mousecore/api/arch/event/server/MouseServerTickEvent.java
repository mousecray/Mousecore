/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.event.server;

import net.minecraft.server.MinecraftServer;
import ru.mousecray.mousecore.api.arch.event.entity.player.MousePlayerTickEvent;

public class MouseServerTickEvent extends MouseServerEvent {
    private final MousePlayerTickEvent.Phase phase;

    public MouseServerTickEvent(MinecraftServer server, MousePlayerTickEvent.Phase phase) {
        super(server);
        this.phase = phase;
    }

    public MousePlayerTickEvent.Phase getPhase() { return phase; }
}