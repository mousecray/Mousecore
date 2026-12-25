/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.content.builtin;

import ru.mousecray.mousecore.api.arch.loader.common.MousePacketLoader;
import ru.mousecray.mousecore.api.arch.net.MousePacketType;
import ru.mousecray.mousecore.api.arch.net.builtin.OpenClientScreenPacket;
import ru.mousecray.mousecore.api.platform.PlatformHelper;

public final class MousePackets implements MousePacketLoader {
    public static final MousePacketType.Client<OpenClientScreenPacket> OPEN_CLIENT_SCREEN = MousePacketType.client(
            OpenClientScreenPacket.class,
            (buf, packet) -> {
                buf.writeResourceLocation(packet.screenId());
                buf.writeByteArray(packet.extraData());
            },
            buf -> new OpenClientScreenPacket(buf.readResourceLocation(), buf.readByteArray()),
            () -> (packet, client) -> PlatformHelper.getInstance().openScreen(
                    packet.screenId(),
                    packet.extraData().length == 0 ? null : buf -> buf.writeBytes(packet.extraData())
            )
    );
}