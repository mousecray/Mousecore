/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.arch.ctx.common;

import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;
import ru.mousecray.mousecore.api.arch.ctx.common.MousePacketContext;
import ru.mousecray.mousecore.api.arch.net.*;
import ru.mousecray.mousecore.arch.net.ForgePacketSender;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

public final class ForgePacketContext implements MousePacketContext {
    private static final String PROTOCOL = "1";

    private final String                                    modId;
    private final SimpleChannel                             channel;
    private final ForgePacketSender                         sender;
    private final Map<ResourceLocation, MousePacketType<?>> registered = new ConcurrentHashMap<>();

    public ForgePacketContext(String modId, ForgePacketSender sender) {
        this.modId = modId;
        this.sender = sender;
        channel = NetworkRegistry.newSimpleChannel(
                ResourceLocation.fromNamespaceAndPath(modId, "main"),
                () -> PROTOCOL,
                PROTOCOL::equals,
                PROTOCOL::equals
        );
        sender.registerChannel(modId, channel);
    }

    @Override
    public ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(modId, path);
    }

    @Override
    public <T extends MousePacket> MousePacketType<T> createPacket(ResourceLocation id, MousePacketType<T> packetType) {
        Class<T> packetClass = packetType.getPacketClass();
        if (registered.containsKey(id)) {
            throw new IllegalStateException("Duplicate packet id registration: " + id);
        }
        if (!sender.markPacketRegistered(packetClass)) {
            throw new IllegalStateException("Duplicate packet class registration: " + packetClass.getName());
        }

        packetType.bind(id);
        registered.put(id, packetType);
        MousePacketParser<T> codec         = packetType.getCodec();
        int                  discriminator = sender.nextDiscriminator(modId);

        if (packetType instanceof MousePacketType.Server<T> serverType) {
            ServerPacketHandler<T> handler = serverType.getHandler();
            channel.<T>registerMessage(
                    discriminator,
                    packetClass,
                    (packet, buf) -> codec.write(buf, packet),
                    codec::read,
                    (msg, ctxSupplier) -> {
                        NetworkEvent.Context ctx = ctxSupplier.get();
                        ctx.enqueueWork(() -> handler.handle(msg, ctx.getSender()));
                        ctx.setPacketHandled(true);
                    }
            );
        } else if (packetType instanceof MousePacketType.Client<T> clientType) {
            Supplier<ClientPacketHandler<T>> handlerSupplier = clientType.getHandlerSupplier();
            channel.<T>registerMessage(
                    discriminator,
                    packetClass,
                    (packet, buf) -> codec.write(buf, packet),
                    codec::read,
                    (msg, ctxSupplier) -> {
                        NetworkEvent.Context ctx = ctxSupplier.get();
                        ctx.enqueueWork(() -> ClientRunner.run(handlerSupplier, msg));
                        ctx.setPacketHandled(true);
                    }
            );
        } else if (packetType instanceof MousePacketType.Both<T> bothType) {
            ServerPacketHandler<T>           serverHandler         = bothType.getServerHandler();
            Supplier<ClientPacketHandler<T>> clientHandlerSupplier = bothType.getClientHandlerSupplier();
            channel.<T>registerMessage(
                    discriminator,
                    packetClass,
                    (packet, buf) -> codec.write(buf, packet),
                    codec::read,
                    (msg, ctxSupplier) -> {
                        NetworkEvent.Context ctx = ctxSupplier.get();
                        if (ctx.getDirection().getReceptionSide() == LogicalSide.SERVER) {
                            ctx.enqueueWork(() -> serverHandler.handle(msg, ctx.getSender()));
                        } else {
                            ctx.enqueueWork(() -> ClientRunner.run(clientHandlerSupplier, msg));
                        }
                        ctx.setPacketHandled(true);
                    }
            );
        }
        return packetType;
    }

    @Override
    public boolean isRegistered(ResourceLocation id) {
        return registered.containsKey(id);
    }

    @Override
    public boolean isRegistered(MousePacketType<?> instance) {
        return registered.containsValue(instance);
    }

    private static final class ClientRunner {
        static <T extends MousePacket> void run(Supplier<ClientPacketHandler<T>> handlerSupplier, T msg) {
            handlerSupplier.get().handle(msg, Minecraft.getInstance());
        }
    }
}