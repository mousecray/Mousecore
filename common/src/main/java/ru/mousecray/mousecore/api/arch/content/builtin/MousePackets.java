/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.content.builtin;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import ru.mousecray.mousecore.api.arch.loader.common.MousePacketLoader;
import ru.mousecray.mousecore.api.arch.net.MousePacketType;
import ru.mousecray.mousecore.api.arch.net.builtin.*;
import ru.mousecray.mousecore.api.minecraft.achor.MouseAnchorType;
import ru.mousecray.mousecore.api.minecraft.achor.MouseAnchors;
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

    public static final MousePacketType.Client<SyncEntityAnchorPacket> SYNC_ENTITY_ANCHOR = MousePacketType.client(
            SyncEntityAnchorPacket.class,
            (buf, packet) -> {
                buf.writeVarInt(packet.entityId());
                buf.writeResourceLocation(packet.anchorId());
                buf.writeBoolean(packet.removed());
                buf.writeNbt(packet.data());
            },
            buf -> {
                int         entityId = buf.readVarInt();
                var         anchorId = buf.readResourceLocation();
                boolean     removed  = buf.readBoolean();
                CompoundTag data     = buf.readNbt();
                return new SyncEntityAnchorPacket(entityId, anchorId, removed, data != null ? data : new CompoundTag());
            },
            () -> (packet, client) -> {
                if (client.level == null) return;
                Entity entity = client.level.getEntity(packet.entityId());
                if (entity == null) return;
                MouseAnchorType<?> type = MouseAnchorType.get(packet.anchorId());
                if (type == null) return;
                MouseAnchors.applySync(entity, type, packet.removed(), packet.data());
            }
    );

    public static final MousePacketType.Client<SyncBlockEntityAnchorPacket> SYNC_BLOCK_ENTITY_ANCHOR = MousePacketType.client(
            SyncBlockEntityAnchorPacket.class,
            (buf, packet) -> {
                buf.writeBlockPos(packet.pos());
                buf.writeResourceLocation(packet.anchorId());
                buf.writeBoolean(packet.removed());
                buf.writeNbt(packet.data());
            },
            buf -> {
                var         pos      = buf.readBlockPos();
                var         anchorId = buf.readResourceLocation();
                boolean     removed  = buf.readBoolean();
                CompoundTag data     = buf.readNbt();
                return new SyncBlockEntityAnchorPacket(pos, anchorId, removed, data != null ? data : new CompoundTag());
            },
            () -> (packet, client) -> {
                if (client.level == null) return;
                BlockEntity be = client.level.getBlockEntity(packet.pos());
                if (be == null) return;
                MouseAnchorType<?> type = MouseAnchorType.get(packet.anchorId());
                if (type == null) return;
                MouseAnchors.applySync(be, type, packet.removed(), packet.data());
            }
    );

    public static final MousePacketType.Client<SyncLevelAnchorPacket> SYNC_LEVEL_ANCHOR = MousePacketType.client(
            SyncLevelAnchorPacket.class,
            (buf, packet) -> {
                buf.writeResourceLocation(packet.dimensionId());
                buf.writeResourceLocation(packet.anchorId());
                buf.writeBoolean(packet.removed());
                buf.writeNbt(packet.data());
            },
            buf -> {
                var         dimId    = buf.readResourceLocation();
                var         anchorId = buf.readResourceLocation();
                boolean     removed  = buf.readBoolean();
                CompoundTag data     = buf.readNbt();
                return new SyncLevelAnchorPacket(dimId, anchorId, removed, data != null ? data : new CompoundTag());
            },
            () -> (packet, client) -> {
                if (client.level == null) return;
                if (!client.level.dimension().location().equals(packet.dimensionId())) return;
                MouseAnchorType<?> type = MouseAnchorType.get(packet.anchorId());
                if (type == null) return;
                MouseAnchors.applySync(client.level, type, packet.removed(), packet.data());
            }
    );

    public static final MousePacketType.Client<SyncChunkAnchorPacket> SYNC_CHUNK_ANCHOR = MousePacketType.client(
            SyncChunkAnchorPacket.class,
            (buf, packet) -> {
                buf.writeChunkPos(packet.pos());
                buf.writeResourceLocation(packet.anchorId());
                buf.writeBoolean(packet.removed());
                buf.writeNbt(packet.data());
            },
            buf -> {
                var         pos      = buf.readChunkPos();
                var         anchorId = buf.readResourceLocation();
                boolean     removed  = buf.readBoolean();
                CompoundTag data     = buf.readNbt();
                return new SyncChunkAnchorPacket(pos, anchorId, removed, data != null ? data : new CompoundTag());
            },
            () -> (packet, client) -> {
                if (client.level == null) return;
                LevelChunk chunk = client.level.getChunkSource().getChunkNow(packet.pos().x, packet.pos().z);
                if (chunk == null) return;
                MouseAnchorType<?> type = MouseAnchorType.get(packet.anchorId());
                if (type == null) return;
                MouseAnchors.applySync(chunk, type, packet.removed(), packet.data());
            }
    );
}