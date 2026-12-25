/*******************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 ******************************************************************************/

package ru.mousecray.mousecore.arch.net;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import ru.mousecray.mousecore.api.arch.net.MousePacket;
import ru.mousecray.mousecore.api.arch.net.MousePacketSender;
import ru.mousecray.mousecore.api.arch.net.MousePacketType;

public final class FabricPacketSender implements MousePacketSender {
    @Override
    public <T extends MousePacket> void sendToPlayer(ServerPlayer player, MousePacketType.Client<T> packetType, T packet) {
        ResourceLocation id  = packetType.requireId();
        FriendlyByteBuf  buf = PacketByteBufs.create();
        packetType.getCodec().write(buf, packet);
        ServerPlayNetworking.send(player, id, buf);
    }

    @Override
    public <T extends MousePacket> void sendToAll(MinecraftServer server, MousePacketType.Client<T> packetType, T packet) {
        ResourceLocation id  = packetType.requireId();
        FriendlyByteBuf  buf = PacketByteBufs.create();
        packetType.getCodec().write(buf, packet);
        try {
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                ServerPlayNetworking.send(player, id, PacketByteBufs.copy(buf));
            }
        } finally {
            buf.release();
        }
    }

    @Override
    public <T extends MousePacket> void sendToServer(MousePacketType.Server<T> packetType, T packet) {
        ResourceLocation id  = packetType.requireId();
        FriendlyByteBuf  buf = PacketByteBufs.create();
        packetType.getCodec().write(buf, packet);
        ClientPlayNetworking.send(id, buf);
    }
}