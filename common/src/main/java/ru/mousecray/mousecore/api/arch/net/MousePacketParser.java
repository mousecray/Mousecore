/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.net;

import net.minecraft.network.FriendlyByteBuf;

public interface MousePacketParser<T extends MousePacket> {
    Class<T> packetClass();
    void write(FriendlyByteBuf buf, T packet);
    T read(FriendlyByteBuf buf);
}