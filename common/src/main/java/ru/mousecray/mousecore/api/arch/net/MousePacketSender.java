/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.net;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

public interface MousePacketSender {
    <T extends MousePacket> void sendToPlayer(ServerPlayer player, MousePacketType.Client<T> packetType, T packet);
    <T extends MousePacket> void sendToPlayer(ServerPlayer player, MousePacketType.Both<T> packetType, T packet);
    <T extends MousePacket> void sendToAll(MinecraftServer server, MousePacketType.Client<T> packetType, T packet);
    <T extends MousePacket> void sendToAll(MinecraftServer server, MousePacketType.Both<T> packetType, T packet);
    <T extends MousePacket> void sendToServer(MousePacketType.Server<T> packetType, T packet);
    <T extends MousePacket> void sendToServer(MousePacketType.Both<T> packetType, T packet);
}