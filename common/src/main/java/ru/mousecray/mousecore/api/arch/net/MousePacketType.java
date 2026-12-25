/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.net;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import ru.mousecray.mousecore.api.platform.PlatformHelper;

import javax.annotation.Nullable;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;

public abstract sealed class MousePacketType<T extends MousePacket> permits MousePacketType.Client, MousePacketType.Server, MousePacketType.Both {
    private final     Direction            direction;
    private final     MousePacketParser<T> codec;
    @Nullable private ResourceLocation     id;

    private MousePacketType(Direction direction, MousePacketParser<T> codec) {
        this.direction = direction;
        this.codec = codec;
    }

    public static <T extends MousePacket> Server<T> server(
            MousePacketParser<T> codec,
            ServerPacketHandler<T> handler
    ) {
        return new Server<>(codec, handler);
    }

    public static <T extends MousePacket> Server<T> server(
            Class<T> packetClass,
            BiConsumer<FriendlyByteBuf, T> writer,
            Function<FriendlyByteBuf, T> reader,
            ServerPacketHandler<T> handler
    ) {
        return new Server<>(parserOf(packetClass, writer, reader), handler);
    }

    public static <T extends MousePacket> Client<T> client(
            MousePacketParser<T> codec,
            Supplier<ClientPacketHandler<T>> handlerSupplier
    ) {
        return new Client<>(codec, handlerSupplier);
    }

    public static <T extends MousePacket> Client<T> client(
            Class<T> packetClass,
            BiConsumer<FriendlyByteBuf, T> writer,
            Function<FriendlyByteBuf, T> reader,
            Supplier<ClientPacketHandler<T>> handlerSupplier
    ) {
        return new Client<>(parserOf(packetClass, writer, reader), handlerSupplier);
    }

    public static <T extends MousePacket> Both<T> both(
            MousePacketParser<T> codec,
            ServerPacketHandler<T> serverHandler,
            Supplier<ClientPacketHandler<T>> clientHandlerSupplier
    ) {
        return new Both<>(codec, serverHandler, clientHandlerSupplier);
    }

    public static <T extends MousePacket> Both<T> both(
            Class<T> packetClass,
            BiConsumer<FriendlyByteBuf, T> writer,
            Function<FriendlyByteBuf, T> reader,
            ServerPacketHandler<T> serverHandler,
            Supplier<ClientPacketHandler<T>> clientHandlerSupplier
    ) {
        return new Both<>(parserOf(packetClass, writer, reader), serverHandler, clientHandlerSupplier);
    }

    private static <T extends MousePacket> MousePacketParser<T> parserOf(
            Class<T> packetClass,
            BiConsumer<FriendlyByteBuf, T> writer,
            Function<FriendlyByteBuf, T> reader
    ) {
        return new MousePacketParser<>() {
            @Override
            public Class<T> packetClass() {
                return packetClass;
            }

            @Override
            public void write(FriendlyByteBuf buf, T packet) {
                writer.accept(buf, packet);
            }

            @Override
            public T read(FriendlyByteBuf buf) {
                return reader.apply(buf);
            }
        };
    }

    public void bind(ResourceLocation id) {
        if (this.id != null && !this.id.equals(id)) {
            throw new IllegalStateException("Packet type already bound to '" + this.id + "', cannot rebind to '" + id + "'");
        }
        this.id = id;
    }

    public ResourceLocation requireId() {
        if (id == null) {
            throw new IllegalStateException("Packet type is not registered: " + getPacketClass().getName());
        }
        return id;
    }

    @Nullable
    public ResourceLocation getId() {
        return id;
    }

    public Direction getDirection() {
        return direction;
    }

    public MousePacketParser<T> getCodec() {
        return codec;
    }

    public Class<T> getPacketClass() {
        return codec.packetClass();
    }

    public static final class Client<T extends MousePacket> extends MousePacketType<T> {
        private final Supplier<ClientPacketHandler<T>> handlerSupplier;

        private Client(MousePacketParser<T> codec, Supplier<ClientPacketHandler<T>> handlerSupplier) {
            super(Direction.CLIENTBOUND, codec);
            this.handlerSupplier = handlerSupplier;
        }

        public Supplier<ClientPacketHandler<T>> getHandlerSupplier() {
            return handlerSupplier;
        }

        public void sendToPlayer(ServerPlayer player, T packet) {
            PlatformHelper.getInstance().getPacketSender().sendToPlayer(player, this, packet);
        }

        public void sendToAll(MinecraftServer server, T packet) {
            PlatformHelper.getInstance().getPacketSender().sendToAll(server, this, packet);
        }
    }

    public static final class Server<T extends MousePacket> extends MousePacketType<T> {
        private final ServerPacketHandler<T> handler;

        private Server(MousePacketParser<T> codec, ServerPacketHandler<T> handler) {
            super(Direction.SERVERBOUND, codec);
            this.handler = handler;
        }

        public ServerPacketHandler<T> getHandler() {
            return handler;
        }

        public void sendToServer(T packet) {
            PlatformHelper.getInstance().getPacketSender().sendToServer(this, packet);
        }
    }

    public static final class Both<T extends MousePacket> extends MousePacketType<T> {
        private final ServerPacketHandler<T>           serverHandler;
        private final Supplier<ClientPacketHandler<T>> clientHandlerSupplier;

        private Both(
                MousePacketParser<T> codec,
                ServerPacketHandler<T> serverHandler,
                Supplier<ClientPacketHandler<T>> clientHandlerSupplier
        ) {
            super(Direction.BOTH, codec);
            this.serverHandler = serverHandler;
            this.clientHandlerSupplier = clientHandlerSupplier;
        }

        public ServerPacketHandler<T> getServerHandler() {
            return serverHandler;
        }

        public Supplier<ClientPacketHandler<T>> getClientHandlerSupplier() {
            return clientHandlerSupplier;
        }

        public void sendToPlayer(ServerPlayer player, T packet) {
            PlatformHelper.getInstance().getPacketSender().sendToPlayer(player, this, packet);
        }

        public void sendToAll(MinecraftServer server, T packet) {
            PlatformHelper.getInstance().getPacketSender().sendToAll(server, this, packet);
        }

        public void sendToServer(T packet) {
            PlatformHelper.getInstance().getPacketSender().sendToServer(this, packet);
        }
    }

    public enum Direction {
        SERVERBOUND,
        CLIENTBOUND,
        BOTH
    }
}