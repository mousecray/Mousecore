/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.net;

import net.minecraft.server.level.ServerPlayer;

@FunctionalInterface
public interface ServerboundHandler<T extends MousePacket> {
    void handle(T packet, ServerPlayer sender);
}