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
import ru.mousecray.mousecore.api.arch.net.MousePacketParser;
import ru.mousecray.mousecore.api.arch.net.MousePacketSender;
import ru.mousecray.mousecore.arch.ctx.common.FabricPacketContext;

public final class FabricPacketSender implements MousePacketSender {
    @SuppressWarnings("unchecked") @Override
    public <T extends MousePacket> void sendToPlayer(ServerPlayer player, ResourceLocation id, T packet) {
        MousePacketParser<T> codec = (MousePacketParser<T>) FabricPacketContext.getCodec(id);
        if (codec == null) throw new IllegalArgumentException("No packet codec registered for id: " + id);
        FriendlyByteBuf buf = PacketByteBufs.create();
        codec.write(buf, packet);
        ServerPlayNetworking.send(player, id, buf);
    }

    @SuppressWarnings("unchecked") @Override
    public <T extends MousePacket> void sendToAll(MinecraftServer server, ResourceLocation id, T packet) {
        MousePacketParser<T> codec = (MousePacketParser<T>) FabricPacketContext.getCodec(id);
        if (codec == null) throw new IllegalArgumentException("No packet codec registered for id: " + id);
        FriendlyByteBuf buf = PacketByteBufs.create();
        codec.write(buf, packet);

        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            ServerPlayNetworking.send(player, id, PacketByteBufs.copy(buf));
        }
    }

    @SuppressWarnings("unchecked") @Override
    public <T extends MousePacket> void sendToServer(ResourceLocation id, T packet) {
        MousePacketParser<T> codec = (MousePacketParser<T>) FabricPacketContext.getCodec(id);
        if (codec == null) throw new IllegalArgumentException("No packet codec registered for id: " + id);
        FriendlyByteBuf buf = PacketByteBufs.create();
        codec.write(buf, packet);
        ClientPlayNetworking.send(id, buf);
    }
}