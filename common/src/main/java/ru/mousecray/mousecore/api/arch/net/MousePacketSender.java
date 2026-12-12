/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.net;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

public interface MousePacketSender {
    <T extends MousePacket> void sendToPlayer(ServerPlayer player, ResourceLocation id, T packet);
    <T extends MousePacket> void sendToAll(MinecraftServer server, ResourceLocation id, T packet);
    <T extends MousePacket> void sendToServer(ResourceLocation id, T packet);
}