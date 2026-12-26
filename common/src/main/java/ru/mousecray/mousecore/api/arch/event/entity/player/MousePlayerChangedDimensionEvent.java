/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.event.entity.player;

import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import ru.mousecray.mousecore.api.utils.MouseSide;

public class MousePlayerChangedDimensionEvent extends MousePlayerEvent {
    private final ResourceKey<Level> from;
    private final ResourceKey<Level> to;

    public MousePlayerChangedDimensionEvent(ServerPlayer player, ResourceKey<Level> from, ResourceKey<Level> to) {
        super(player);
        this.from = from;
        this.to = to;
    }

    @Override public MouseSide getSide()      { return MouseSide.SERVER; }
    @Override public ServerPlayer getEntity() { return (ServerPlayer) super.getEntity(); }
    public ResourceKey<Level> getFrom()       { return from; }
    public ResourceKey<Level> getTo()         { return to; }
}