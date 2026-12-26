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

public class MouseClientPlayerLoggedInEvent extends MouseEvent {
    private final LocalPlayer         player;
    private final MultiPlayerGameMode gameMode;
    private final Connection          connection;

    public MouseClientPlayerLoggedInEvent(LocalPlayer player, MultiPlayerGameMode gameMode, Connection connection) {
        this.player = player;
        this.gameMode = gameMode;
        this.connection = connection;
    }

    @Override public MouseSide getSide()     { return MouseSide.CLIENT; }

    public LocalPlayer getPlayer()           { return player; }
    public MultiPlayerGameMode getGameMode() { return gameMode; }
    public Connection getConnection()        { return connection; }
}