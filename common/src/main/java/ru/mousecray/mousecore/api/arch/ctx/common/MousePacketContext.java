/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.ctx.common;

import net.minecraft.resources.ResourceLocation;
import ru.mousecray.mousecore.api.arch.net.*;

import java.util.function.Supplier;

public interface MousePacketContext {
    ResourceLocation id(String path);

    <T extends MousePacket> MousePacketType<T> createPacket(ResourceLocation id, MousePacketType<T> packetType);

    default <T extends MousePacket> MousePacketType.Server<T> createServer(ResourceLocation id, MousePacketParser<T> codec, ServerPacketHandler<T> handler) {
        MousePacketType.Server<T> type = MousePacketType.server(codec, handler);
        createPacket(id, type);
        return type;
    }

    default <T extends MousePacket> MousePacketType.Client<T> createClient(ResourceLocation id, MousePacketParser<T> codec, Supplier<ClientPacketHandler<T>> handlerSupplier) {
        MousePacketType.Client<T> type = MousePacketType.client(codec, handlerSupplier);
        createPacket(id, type);
        return type;
    }

    default <T extends MousePacket> MousePacketType.Both<T> createBoth(
            ResourceLocation id,
            MousePacketParser<T> codec,
            ServerPacketHandler<T> serverHandler,
            Supplier<ClientPacketHandler<T>> clientHandlerSupplier
    ) {
        MousePacketType.Both<T> type = MousePacketType.both(codec, serverHandler, clientHandlerSupplier);
        createPacket(id, type);
        return type;
    }

    boolean isRegistered(ResourceLocation id);
    boolean isRegistered(MousePacketType<?> instance);
}