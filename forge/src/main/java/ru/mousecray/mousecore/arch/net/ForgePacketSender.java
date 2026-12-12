/*******************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 ******************************************************************************/

package ru.mousecray.mousecore.arch.net;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;
import ru.mousecray.mousecore.api.arch.net.MousePacket;
import ru.mousecray.mousecore.api.arch.net.MousePacketSender;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public final class ForgePacketSender implements MousePacketSender {

    private final Map<String, SimpleChannel> channels       = new ConcurrentHashMap<>();
    private final Map<String, AtomicInteger> discriminators = new ConcurrentHashMap<>();

    public void registerChannel(String modId, SimpleChannel channel) {
        channels.put(modId, channel);
        discriminators.putIfAbsent(modId, new AtomicInteger());
    }

    public int nextDiscriminator(String modId) {
        return discriminators.computeIfAbsent(modId, k -> new AtomicInteger()).getAndIncrement();
    }

    @Override
    public <T extends MousePacket> void sendToPlayer(ServerPlayer player, ResourceLocation id, T packet) {
        channelFor(id).send(PacketDistributor.PLAYER.with(() -> player), packet);
    }

    @Override
    public <T extends MousePacket> void sendToAll(MinecraftServer server, ResourceLocation id, T packet) {
        channelFor(id).send(PacketDistributor.ALL.noArg(), packet);
    }

    @Override public <T extends MousePacket> void sendToServer(ResourceLocation id, T packet) { channelFor(id).sendToServer(packet); }

    private SimpleChannel channelFor(ResourceLocation id) {
        SimpleChannel ch = channels.get(id.getNamespace());
        if (ch == null) throw new IllegalArgumentException("No network channel registered for namespace: " + id.getNamespace());
        return ch;
    }
}