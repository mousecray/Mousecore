/*******************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 ******************************************************************************/

package ru.mousecray.mousecore.arch.ctx.server;

import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;
import ru.mousecray.mousecore.api.arch.ctx.server.MousePacketContext;
import ru.mousecray.mousecore.api.arch.net.ClientboundHandler;
import ru.mousecray.mousecore.api.arch.net.MousePacket;
import ru.mousecray.mousecore.api.arch.net.MousePacketCodec;
import ru.mousecray.mousecore.api.arch.net.ServerboundHandler;
import ru.mousecray.mousecore.arch.net.ForgePacketSender;

public final class ForgePacketContext implements MousePacketContext {
    private static final String PROTOCOL = "1";

    private final String            modId;
    private final SimpleChannel     channel;
    private final ForgePacketSender sender;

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
    public <T extends MousePacket> void createServerbound(ResourceLocation id, MousePacketCodec<T> codec, ServerboundHandler<T> handler) {
        int discriminator = sender.nextDiscriminator(modId);
        channel.<T>registerMessage(
                discriminator,
                codec.packetClass(),
                (packet, buf) -> codec.write(buf, packet), // Порядок аргументов Forge: (msg, buf)
                codec::read,
                (msg, ctxSupplier) -> {
                    NetworkEvent.Context ctx = ctxSupplier.get();
                    ctx.enqueueWork(() -> handler.handle(msg, ctx.getSender()));
                    ctx.setPacketHandled(true);
                }
        );
    }

    @Override
    public <T extends MousePacket> void createClientbound(ResourceLocation id, MousePacketCodec<T> codec, ClientboundHandler<T> handler) {
        int discriminator = sender.nextDiscriminator(modId);
        channel.<T>registerMessage(
                discriminator,
                codec.packetClass(),
                (packet, buf) -> codec.write(buf, packet),
                codec::read,
                (msg, ctxSupplier) -> {
                    NetworkEvent.Context ctx = ctxSupplier.get();
                    ctx.enqueueWork(() -> ClientRunner.run(handler, msg));
                    ctx.setPacketHandled(true);
                }
        );
    }

    private static final class ClientRunner {
        static <T extends MousePacket> void run(ClientboundHandler<T> handler, T msg) {
            handler.handle(msg, Minecraft.getInstance());
        }
    }
}