/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.net;

import net.minecraft.client.Minecraft;

@FunctionalInterface
public interface ClientPacketHandler<T extends MousePacket> {
    void handle(T packet, Minecraft client);
}