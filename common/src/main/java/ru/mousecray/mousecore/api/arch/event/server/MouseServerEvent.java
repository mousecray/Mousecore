/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.event.server;

import net.minecraft.server.MinecraftServer;
import ru.mousecray.mousecore.api.arch.event.MouseEvent;
import ru.mousecray.mousecore.api.utils.MouseSide;

public abstract class MouseServerEvent extends MouseEvent {
    private final MinecraftServer server;

    protected MouseServerEvent(MinecraftServer server) {
        this.server = server;
    }

    @Override public MouseSide getSide() { return MouseSide.SERVER; }
    public MinecraftServer getServer()   { return server; }
}