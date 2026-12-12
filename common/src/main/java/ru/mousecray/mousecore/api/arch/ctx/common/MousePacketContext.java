/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.ctx.common;

import net.minecraft.resources.ResourceLocation;
import ru.mousecray.mousecore.api.arch.net.ClientPacketHandler;
import ru.mousecray.mousecore.api.arch.net.MousePacket;
import ru.mousecray.mousecore.api.arch.net.MousePacketParser;
import ru.mousecray.mousecore.api.arch.net.ServerPacketHandler;

public interface MousePacketContext {
    <T extends MousePacket> void createServer(ResourceLocation id, MousePacketParser<T> codec, ServerPacketHandler<T> handler);
    <T extends MousePacket> void createClient(ResourceLocation id, MousePacketParser<T> codec, ClientPacketHandler<T> handler);
}