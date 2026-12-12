/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.ctx.server;

import net.minecraft.resources.ResourceLocation;
import ru.mousecray.mousecore.api.arch.net.ClientboundHandler;
import ru.mousecray.mousecore.api.arch.net.MousePacket;
import ru.mousecray.mousecore.api.arch.net.MousePacketCodec;
import ru.mousecray.mousecore.api.arch.net.ServerboundHandler;

public interface MousePacketContext {
    <T extends MousePacket> void createServerbound(ResourceLocation id, MousePacketCodec<T> codec, ServerboundHandler<T> handler);
    <T extends MousePacket> void createClientbound(ResourceLocation id, MousePacketCodec<T> codec, ClientboundHandler<T> handler);
}