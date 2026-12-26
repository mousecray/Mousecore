/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.event.client.network;

import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.Connection;
import ru.mousecray.mousecore.api.arch.event.MouseEvent;
import ru.mousecray.mousecore.api.utils.MouseSide;

import javax.annotation.Nullable;

public class MouseClientPlayerLoggedOutEvent extends MouseEvent {
    @Nullable private final LocalPlayer         player;
    @Nullable private final MultiPlayerGameMode gameMode;
    @Nullable private final Connection          connection;

    public MouseClientPlayerLoggedOutEvent(@Nullable LocalPlayer player, @Nullable MultiPlayerGameMode gameMode, @Nullable Connection connection) {
        this.player = player;
        this.gameMode = gameMode;
        this.connection = connection;
    }

    @Override public MouseSide getSide()               { return MouseSide.CLIENT; }

    @Nullable public LocalPlayer getPlayer()           { return player; }
    @Nullable public MultiPlayerGameMode getGameMode() { return gameMode; }
    @Nullable public Connection getConnection()        { return connection; }
}