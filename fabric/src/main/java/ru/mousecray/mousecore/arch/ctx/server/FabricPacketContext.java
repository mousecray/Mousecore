/*******************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 ******************************************************************************/

package ru.mousecray.mousecore.arch.ctx.server;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import ru.mousecray.mousecore.api.arch.ctx.server.MousePacketContext;
import ru.mousecray.mousecore.api.arch.net.ClientboundHandler;
import ru.mousecray.mousecore.api.arch.net.MousePacket;
import ru.mousecray.mousecore.api.arch.net.MousePacketCodec;
import ru.mousecray.mousecore.api.arch.net.ServerboundHandler;
import ru.mousecray.mousecore.api.platform.PlatformHelper;
import ru.mousecray.mousecore.arch.net.FabricPacketSender;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class FabricPacketContext implements MousePacketContext {
    private static final Map<ResourceLocation, MousePacketCodec<?>> CODECS = new ConcurrentHashMap<>();

    private final String             modId;
    private final FabricPacketSender sender;

    public FabricPacketContext(String modId, FabricPacketSender sender) {
        this.modId = modId;
        this.sender = sender;
    }

    public static MousePacketCodec<?> getCodec(ResourceLocation id) {
        return CODECS.get(id);
    }

    @Override
    public <T extends MousePacket> void createServerbound(ResourceLocation id, MousePacketCodec<T> codec, ServerboundHandler<T> handler) {
        CODECS.put(id, codec);
        ServerPlayNetworking.registerGlobalReceiver(id, (server, player, netHandler, buf, responseSender) -> {
            T packet = codec.read(buf);
            server.execute(() -> handler.handle(packet, player));
        });
    }

    @Override
    public <T extends MousePacket> void createClientbound(ResourceLocation id, MousePacketCodec<T> codec, ClientboundHandler<T> handler) {
        CODECS.put(id, codec);
        if (!PlatformHelper.getInstance().isClientSide()) return;

        ClientPlayNetworking.registerGlobalReceiver(id, (client, netHandler, buf, responseSender) -> {
            T packet = codec.read(buf);
            client.execute(() -> handler.handle(packet, Minecraft.getInstance()));
        });
    }
}