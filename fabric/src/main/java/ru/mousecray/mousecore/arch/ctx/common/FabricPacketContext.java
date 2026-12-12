/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.arch.ctx.common;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import ru.mousecray.mousecore.api.arch.ctx.common.MousePacketContext;
import ru.mousecray.mousecore.api.arch.net.ClientPacketHandler;
import ru.mousecray.mousecore.api.arch.net.MousePacket;
import ru.mousecray.mousecore.api.arch.net.MousePacketParser;
import ru.mousecray.mousecore.api.arch.net.ServerPacketHandler;
import ru.mousecray.mousecore.api.platform.PlatformHelper;
import ru.mousecray.mousecore.arch.net.FabricPacketSender;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class FabricPacketContext implements MousePacketContext {
    private static final Map<ResourceLocation, MousePacketParser<?>> CODECS = new ConcurrentHashMap<>();

    private final String             modId;
    private final FabricPacketSender sender;

    public FabricPacketContext(String modId, FabricPacketSender sender) {
        this.modId = modId;
        this.sender = sender;
    }

    public static MousePacketParser<?> getCodec(ResourceLocation id) {
        return CODECS.get(id);
    }

    @Override
    public <T extends MousePacket> void createServer(ResourceLocation id, MousePacketParser<T> codec, ServerPacketHandler<T> handler) {
        CODECS.put(id, codec);
        ServerPlayNetworking.registerGlobalReceiver(id, (server, player, netHandler, buf, responseSender) -> {
            T packet = codec.read(buf);
            server.execute(() -> handler.handle(packet, player));
        });
    }

    @Override
    public <T extends MousePacket> void createClient(ResourceLocation id, MousePacketParser<T> codec, ClientPacketHandler<T> handler) {
        CODECS.put(id, codec);
        if (!PlatformHelper.getInstance().isClientSide()) return;

        ClientPlayNetworking.registerGlobalReceiver(id, (client, netHandler, buf, responseSender) -> {
            T packet = codec.read(buf);
            client.execute(() -> handler.handle(packet, Minecraft.getInstance()));
        });
    }
}