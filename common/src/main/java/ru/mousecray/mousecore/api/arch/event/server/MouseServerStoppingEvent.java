/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.event.server;

import net.minecraft.server.MinecraftServer;

public class MouseServerStoppingEvent extends MouseServerEvent {
    public MouseServerStoppingEvent(MinecraftServer server) { super(server); }
}