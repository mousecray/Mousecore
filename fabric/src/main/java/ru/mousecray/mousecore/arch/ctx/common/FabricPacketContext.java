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
import ru.mousecray.mousecore.api.arch.net.*;
import ru.mousecray.mousecore.api.platform.PlatformHelper;
import ru.mousecray.mousecore.arch.net.FabricPacketSender;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

public final class FabricPacketContext implements MousePacketContext {
    private static final Set<Class<? extends MousePacket>> REGISTERED_CLASSES = ConcurrentHashMap.newKeySet();

    private final String                                    modId;
    private final FabricPacketSender                        sender;
    private final Map<ResourceLocation, MousePacketType<?>> registered = new ConcurrentHashMap<>();

    public FabricPacketContext(String modId, FabricPacketSender sender) {
        this.modId = modId;
        this.sender = sender;
    }

    @Override
    public ResourceLocation id(String path) {
        return new ResourceLocation(modId, path);
    }

    @Override
    public <T extends MousePacket> MousePacketType<T> createPacket(ResourceLocation id, MousePacketType<T> packetType) {
        Class<T> packetClass = packetType.getPacketClass();
        if (registered.containsKey(id)) {
            throw new IllegalStateException("Duplicate packet id registration: " + id);
        }
        if (!REGISTERED_CLASSES.add(packetClass)) {
            throw new IllegalStateException("Duplicate packet class registration: " + packetClass.getName());
        }

        packetType.bind(id);
        registered.put(id, packetType);
        MousePacketParser<T> codec = packetType.getCodec();

        if (packetType instanceof MousePacketType.Server<T> serverType) {
            registerServer(id, codec, serverType.getHandler());
        } else if (packetType instanceof MousePacketType.Client<T> clientType) {
            if (PlatformHelper.getInstance().isClientSide()) {
                ClientRegistrar.register(id, codec, clientType.getHandlerSupplier());
            }
        } else if (packetType instanceof MousePacketType.Both<T> bothType) {
            registerServer(id, codec, bothType.getServerHandler());
            if (PlatformHelper.getInstance().isClientSide()) {
                ClientRegistrar.register(id, codec, bothType.getClientHandlerSupplier());
            }
        }
        return packetType;
    }

    private <T extends MousePacket> void registerServer(
            ResourceLocation id,
            MousePacketParser<T> codec,
            ServerPacketHandler<T> handler
    ) {
        ServerPlayNetworking.registerGlobalReceiver(id, (server, player, netHandler, buf, responseSender) -> {
            T packet = codec.read(buf);
            server.execute(() -> handler.handle(packet, player));
        });
    }

    @Override
    public boolean isRegistered(ResourceLocation id) {
        return registered.containsKey(id);
    }

    @Override
    public boolean isRegistered(MousePacketType<?> instance) {
        return registered.containsValue(instance);
    }

    private static final class ClientRegistrar {
        static <T extends MousePacket> void register(
                ResourceLocation id,
                MousePacketParser<T> codec,
                Supplier<ClientPacketHandler<T>> handlerSupplier
        ) {
            ClientPlayNetworking.registerGlobalReceiver(id, (client, netHandler, buf, responseSender) -> {
                T packet = codec.read(buf);
                client.execute(() -> handlerSupplier.get().handle(packet, Minecraft.getInstance()));
            });
        }
    }
}