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
import ru.mousecray.mousecore.api.arch.net.MousePacketType;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public final class ForgePacketSender implements MousePacketSender {
    private final Map<String, SimpleChannel>        channels          = new ConcurrentHashMap<>();
    private final Map<String, AtomicInteger>        discriminators    = new ConcurrentHashMap<>();
    private final Set<Class<? extends MousePacket>> registeredClasses = ConcurrentHashMap.newKeySet();

    public void registerChannel(String modId, SimpleChannel channel) {
        channels.put(modId, channel);
        discriminators.putIfAbsent(modId, new AtomicInteger());
    }

    public int nextDiscriminator(String modId) {
        return discriminators.computeIfAbsent(modId, k -> new AtomicInteger()).getAndIncrement();
    }

    public boolean markPacketRegistered(Class<? extends MousePacket> packetClass) {
        return registeredClasses.add(packetClass);
    }

    @Override
    public <T extends MousePacket> void sendToPlayer(ServerPlayer player, MousePacketType.Client<T> packetType, T packet) {
        channelFor(packetType.requireId()).send(PacketDistributor.PLAYER.with(() -> player), packet);
    }

    @Override
    public <T extends MousePacket> void sendToPlayer(ServerPlayer player, MousePacketType.Both<T> packetType, T packet) {
        channelFor(packetType.requireId()).send(PacketDistributor.PLAYER.with(() -> player), packet);
    }

    @Override
    public <T extends MousePacket> void sendToAll(MinecraftServer server, MousePacketType.Client<T> packetType, T packet) {
        channelFor(packetType.requireId()).send(PacketDistributor.ALL.noArg(), packet);
    }

    @Override
    public <T extends MousePacket> void sendToAll(MinecraftServer server, MousePacketType.Both<T> packetType, T packet) {
        channelFor(packetType.requireId()).send(PacketDistributor.ALL.noArg(), packet);
    }

    @Override
    public <T extends MousePacket> void sendToServer(MousePacketType.Server<T> packetType, T packet) {
        channelFor(packetType.requireId()).sendToServer(packet);
    }

    @Override
    public <T extends MousePacket> void sendToServer(MousePacketType.Both<T> packetType, T packet) {
        channelFor(packetType.requireId()).sendToServer(packet);
    }

    private SimpleChannel channelFor(ResourceLocation id) {
        SimpleChannel ch = channels.get(id.getNamespace());
        if (ch == null) {
            throw new IllegalArgumentException("No network channel registered for namespace: " + id.getNamespace());
        }
        return ch;
    }
}