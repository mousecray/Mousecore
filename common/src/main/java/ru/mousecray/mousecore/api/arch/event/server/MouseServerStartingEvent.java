/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.event.server;

import net.minecraft.server.MinecraftServer;

public class MouseServerStartingEvent extends MouseServerEvent {
    public MouseServerStartingEvent(MinecraftServer server) { super(server); }
}