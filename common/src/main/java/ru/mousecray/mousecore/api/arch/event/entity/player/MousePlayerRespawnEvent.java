/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.event.entity.player;

import net.minecraft.server.level.ServerPlayer;
import ru.mousecray.mousecore.api.utils.MouseSide;

public class MousePlayerRespawnEvent extends MousePlayerEvent {
    private final boolean conqueredEnd;

    public MousePlayerRespawnEvent(ServerPlayer player, boolean conqueredEnd) {
        super(player);
        this.conqueredEnd = conqueredEnd;
    }

    @Override public MouseSide getSide()      { return MouseSide.SERVER; }

    @Override public ServerPlayer getEntity() { return (ServerPlayer) super.getEntity(); }

    public boolean isConqueredEnd()           { return conqueredEnd; }
}