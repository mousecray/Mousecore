/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.content.builtin;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import ru.mousecray.mousecore.api.arch.ctx.common.MousePacketContext;
import ru.mousecray.mousecore.api.arch.loader.common.MousePacketLoader;
import ru.mousecray.mousecore.api.arch.net.MousePacketParser;
import ru.mousecray.mousecore.api.arch.net.builtin.OpenClientScreenPacket;
import ru.mousecray.mousecore.api.platform.PlatformHelper;
import ru.mousecray.mousecore.api.utils.MouseStaticData;

public final class MousePackets implements MousePacketLoader {
    public static final ResourceLocation OPEN_CLIENT_SCREEN_ID = ResourceLocation.fromNamespaceAndPath(MouseStaticData.MOUSECORE_MOD_ID, "open_client_screen");

    public static final MousePacketParser<OpenClientScreenPacket> OPEN_CLIENT_SCREEN_CODEC = new MousePacketParser<>() {
        @Override public Class<OpenClientScreenPacket> packetClass() { return OpenClientScreenPacket.class; }

        @Override
        public void write(FriendlyByteBuf buf, OpenClientScreenPacket packet) {
            buf.writeResourceLocation(packet.screenId());
            buf.writeByteArray(packet.extraData());
        }

        @Override
        public OpenClientScreenPacket read(FriendlyByteBuf buf) {
            return new OpenClientScreenPacket(buf.readResourceLocation(), buf.readByteArray());
        }
    };

    @Override
    public void create(MousePacketContext ctx) {
        ctx.createClient(OPEN_CLIENT_SCREEN_ID, OPEN_CLIENT_SCREEN_CODEC, (packet, client) ->
                PlatformHelper.getInstance().openScreen(
                        packet.screenId(),
                        packet.extraData().length == 0 ? null : buf -> buf.writeBytes(packet.extraData())
                )
        );
    }
}