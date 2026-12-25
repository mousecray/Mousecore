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
        sendToPlayerInternal(player, packetType, packet);
    }

    @Override
    public <T extends MousePacket> void sendToPlayer(ServerPlayer player, MousePacketType.Both<T> packetType, T packet) {
        sendToPlayerInternal(player, packetType, packet);
    }

    @Override
    public <T extends MousePacket> void sendToAll(MinecraftServer server, MousePacketType.Client<T> packetType, T packet) {
        sendToAllInternal(server, packetType, packet);
    }

    @Override
    public <T extends MousePacket> void sendToAll(MinecraftServer server, MousePacketType.Both<T> packetType, T packet) {
        sendToAllInternal(server, packetType, packet);
    }

    @Override
    public <T extends MousePacket> void sendToServer(MousePacketType.Server<T> packetType, T packet) {
        sendToServerInternal(packetType, packet);
    }

    @Override
    public <T extends MousePacket> void sendToServer(MousePacketType.Both<T> packetType, T packet) {
        sendToServerInternal(packetType, packet);
    }

    private <T extends MousePacket> void sendToPlayerInternal(ServerPlayer player, MousePacketType<T> packetType, T packet) {
        ResourceLocation id  = packetType.requireId();
        FriendlyByteBuf  buf = PacketByteBufs.create();
        packetType.getCodec().write(buf, packet);
        ServerPlayNetworking.send(player, id, buf);
    }

    private <T extends MousePacket> void sendToAllInternal(MinecraftServer server, MousePacketType<T> packetType, T packet) {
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

    private <T extends MousePacket> void sendToServerInternal(MousePacketType<T> packetType, T packet) {
        ResourceLocation id  = packetType.requireId();
        FriendlyByteBuf  buf = PacketByteBufs.create();
        packetType.getCodec().write(buf, packet);
        ClientPlayNetworking.send(id, buf);
    }
}