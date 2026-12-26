/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.minecraft.achor;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import ru.mousecray.mousecore.api.VariableValue;
import ru.mousecray.mousecore.api.arch.content.builtin.MousePackets;
import ru.mousecray.mousecore.api.arch.net.builtin.SyncBlockEntityAnchorPacket;
import ru.mousecray.mousecore.api.arch.net.builtin.SyncChunkAnchorPacket;
import ru.mousecray.mousecore.api.arch.net.builtin.SyncEntityAnchorPacket;
import ru.mousecray.mousecore.api.arch.net.builtin.SyncLevelAnchorPacket;
import ru.mousecray.mousecore.api.minecraft.nbt.NbtProcessor;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

@SuppressWarnings("resource")
public final class MouseAnchors {
    private static final String CHUNK_ANCHORS_KEY = "MouseCoreAnchors";

    private static final Map<Level, Map<MouseAnchorType<?>, Object>> CLIENT_LEVEL_ANCHORS =
            Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<LevelChunk, CompoundTag>                CHUNK_RAW_ANCHORS    =
            Collections.synchronizedMap(new WeakHashMap<>());

    private MouseAnchors() { }

    @SuppressWarnings("unchecked")
    public static <T> T get(Entity entity, MouseAnchorType<T> type) {
        MouseAnchorHolder               holder = (MouseAnchorHolder) entity;
        Map<MouseAnchorType<?>, Object> map    = holder.mousecore$getOrCreateAnchors();

        Object cached = map.get(type);
        if (cached != null) return (T) cached;

        T instance = type.createDefault();
        if (type.isPersistent()) processorFor(entity, type).ifPresent(tag -> type.read(instance, tag));
        map.put(type, instance);
        return instance;
    }

    @SuppressWarnings("unchecked")
    public static <T> VariableValue<T> getIfPresent(Entity entity, MouseAnchorType<T> type) {
        MouseAnchorHolder               holder = (MouseAnchorHolder) entity;
        Map<MouseAnchorType<?>, Object> map    = holder.mousecore$getAnchorsOrNull();
        if (map != null) {
            Object cached = map.get(type);
            if (cached != null) return VariableValue.create((T) cached);
        }
        if (type.isPersistent() && processorFor(entity, type).exists()) return VariableValue.create(get(entity, type));
        return VariableValue.create();
    }

    public static boolean has(Entity entity, MouseAnchorType<?> type) {
        MouseAnchorHolder               holder = (MouseAnchorHolder) entity;
        Map<MouseAnchorType<?>, Object> map    = holder.mousecore$getAnchorsOrNull();
        if (map != null && map.containsKey(type)) return true;
        return type.isPersistent() && processorFor(entity, type).exists();
    }

    public static void remove(Entity entity, MouseAnchorType<?> type) {
        MouseAnchorHolder               holder = (MouseAnchorHolder) entity;
        Map<MouseAnchorType<?>, Object> map    = holder.mousecore$getAnchorsOrNull();
        if (map != null) map.remove(type);
        if (type.isPersistent()) processorFor(entity, type).removeScope();
        syncEntityRemoval(entity, type);
    }

    @SuppressWarnings({ "rawtypes" })
    public static void flush(Entity entity) {
        MouseAnchorHolder               holder = (MouseAnchorHolder) entity;
        Map<MouseAnchorType<?>, Object> map    = holder.mousecore$getAnchorsOrNull();
        if (map == null || map.isEmpty()) return;

        boolean isServer = !entity.level().isClientSide();
        for (var entry : map.entrySet()) {
            MouseAnchorType type  = entry.getKey();
            Object          value = entry.getValue();
            if (type.isPersistent()) {
                processorFor(entity, type).edit(tag -> {
                    clearTag(tag);
                    type.write(value, tag);
                }, true);
            }
            if (isServer) syncEntityInstance(entity, type, value);
        }
    }

    public static <T> void sync(Entity entity, MouseAnchorType<T> type) {
        if (entity.level().isClientSide()) return;
        if (!has(entity, type)) {
            syncEntityRemoval(entity, type);
            return;
        }
        syncEntityInstance(entity, type, get(entity, type));
    }

    public static void syncAll(ServerPlayer player) {
        if (player.connection == null) return;
        for (MouseAnchorType<?> type : MouseAnchorType.all()) {
            if (has(player, type)) {
                syncEntityTyped(player, type);
            }
        }
        if (player.level() instanceof ServerLevel serverLevel) {
            LevelAnchorSavedData data = LevelAnchorSavedData.get(serverLevel);
            for (MouseAnchorType<?> type : MouseAnchorType.all()) {
                if (data.has(type)) {
                    syncLevelTyped(serverLevel, player, type, data);
                }
            }
        }
    }

    @SuppressWarnings("unchecked")
    public static <T> void applySync(Entity entity, MouseAnchorType<T> type, boolean removed, CompoundTag data) {
        MouseAnchorHolder holder = (MouseAnchorHolder) entity;
        if (removed) {
            Map<MouseAnchorType<?>, Object> map = holder.mousecore$getAnchorsOrNull();
            if (map != null) map.remove(type);
            if (type.isPersistent()) processorFor(entity, type).removeScope();
            return;
        }
        Map<MouseAnchorType<?>, Object> map      = holder.mousecore$getOrCreateAnchors();
        T                               instance = (T) map.get(type);
        if (instance == null) {
            instance = type.createDefault();
            map.put(type, instance);
        }
        type.read(instance, data);
        if (type.isPersistent()) {
            CompoundTag copy = data.copy();
            processorFor(entity, type).edit(tag -> {
                clearTag(tag);
                tag.merge(copy);
            }, true);
        }
    }

    @SuppressWarnings("unchecked")
    public static <T> T get(BlockEntity be, MouseAnchorType<T> type) {
        MouseAnchorHolder               holder = (MouseAnchorHolder) be;
        Map<MouseAnchorType<?>, Object> map    = holder.mousecore$getOrCreateAnchors();

        Object cached = map.get(type);
        if (cached != null) return (T) cached;

        T instance = type.createDefault();
        if (type.isPersistent()) type.getNbtScope().on(be).ifPresent(tag -> type.read(instance, tag));
        map.put(type, instance);
        return instance;
    }

    @SuppressWarnings("unchecked")
    public static <T> VariableValue<T> getIfPresent(BlockEntity be, MouseAnchorType<T> type) {
        MouseAnchorHolder               holder = (MouseAnchorHolder) be;
        Map<MouseAnchorType<?>, Object> map    = holder.mousecore$getAnchorsOrNull();
        if (map != null) {
            Object cached = map.get(type);
            if (cached != null) return VariableValue.create((T) cached);
        }
        if (type.isPersistent() && type.getNbtScope().on(be).exists()) return VariableValue.create(get(be, type));
        return VariableValue.create();
    }

    public static boolean has(BlockEntity be, MouseAnchorType<?> type) {
        MouseAnchorHolder               holder = (MouseAnchorHolder) be;
        Map<MouseAnchorType<?>, Object> map    = holder.mousecore$getAnchorsOrNull();
        if (map != null && map.containsKey(type)) return true;
        return type.isPersistent() && type.getNbtScope().on(be).exists();
    }

    public static void remove(BlockEntity be, MouseAnchorType<?> type) {
        MouseAnchorHolder               holder = (MouseAnchorHolder) be;
        Map<MouseAnchorType<?>, Object> map    = holder.mousecore$getAnchorsOrNull();
        if (map != null) map.remove(type);
        if (type.isPersistent()) {
            type.getNbtScope().on(be).removeScope();
            if (!be.isRemoved()) be.setChanged();
        }
        syncBlockEntityRemoval(be, type);
    }

    @SuppressWarnings({ "rawtypes" })
    public static void flush(BlockEntity be) {
        MouseAnchorHolder               holder = (MouseAnchorHolder) be;
        Map<MouseAnchorType<?>, Object> map    = holder.mousecore$getAnchorsOrNull();
        if (map == null || map.isEmpty()) return;

        boolean isServer = be.getLevel() != null && !be.getLevel().isClientSide();
        boolean dirty    = false;
        for (var entry : map.entrySet()) {
            MouseAnchorType type  = entry.getKey();
            Object          value = entry.getValue();
            if (type.isPersistent()) {
                type.getNbtScope().on(be).edit(tag -> {
                    clearTag(tag);
                    type.write(value, tag);
                }, true);
                dirty = true;
            }
            if (isServer) syncBlockEntityInstance(be, type, value);
        }
        if (dirty && isServer && !be.isRemoved()) be.setChanged();
    }

    public static <T> void sync(BlockEntity be, MouseAnchorType<T> type) {
        if (be.getLevel() == null || be.getLevel().isClientSide()) return;
        if (!has(be, type)) {
            syncBlockEntityRemoval(be, type);
            return;
        }
        syncBlockEntityInstance(be, type, get(be, type));
    }

    public static void syncAll(BlockEntity be, ServerPlayer target) {
        if (target.connection == null) return;
        for (MouseAnchorType<?> type : MouseAnchorType.all()) {
            if (has(be, type)) {
                syncBlockEntityTyped(be, target, type);
            }
        }
    }

    @SuppressWarnings("unchecked")
    public static <T> void applySync(BlockEntity be, MouseAnchorType<T> type, boolean removed, CompoundTag data) {
        MouseAnchorHolder holder = (MouseAnchorHolder) be;
        if (removed) {
            Map<MouseAnchorType<?>, Object> map = holder.mousecore$getAnchorsOrNull();
            if (map != null) map.remove(type);
            if (type.isPersistent()) type.getNbtScope().on(be).removeScope();
            return;
        }
        Map<MouseAnchorType<?>, Object> map      = holder.mousecore$getOrCreateAnchors();
        T                               instance = (T) map.get(type);
        if (instance == null) {
            instance = type.createDefault();
            map.put(type, instance);
        }
        type.read(instance, data);
        if (type.isPersistent()) {
            CompoundTag copy = data.copy();
            type.getNbtScope().on(be).edit(tag -> {
                clearTag(tag);
                tag.merge(copy);
            }, true);
        }
    }

    @SuppressWarnings("unchecked")
    public static <T> T get(Level level, MouseAnchorType<T> type) {
        if (level instanceof ServerLevel serverLevel) {
            return LevelAnchorSavedData.get(serverLevel).get(type);
        }
        Map<MouseAnchorType<?>, Object> map    = getOrCreateClientLevelMap(level);
        Object                          cached = map.get(type);
        if (cached != null) return (T) cached;
        T instance = type.createDefault();
        map.put(type, instance);
        return instance;
    }

    @SuppressWarnings("unchecked")
    public static <T> VariableValue<T> getIfPresent(Level level, MouseAnchorType<T> type) {
        if (level instanceof ServerLevel serverLevel) {
            LevelAnchorSavedData data = LevelAnchorSavedData.get(serverLevel);
            return data.has(type) ? VariableValue.create(data.get(type)) : VariableValue.create();
        }
        Map<MouseAnchorType<?>, Object> map = CLIENT_LEVEL_ANCHORS.get(level);
        if (map != null) {
            Object cached = map.get(type);
            if (cached != null) return VariableValue.create((T) cached);
        }
        return VariableValue.create();
    }

    public static boolean has(Level level, MouseAnchorType<?> type) {
        if (level instanceof ServerLevel serverLevel) {
            return LevelAnchorSavedData.get(serverLevel).has(type);
        }
        Map<MouseAnchorType<?>, Object> map = CLIENT_LEVEL_ANCHORS.get(level);
        return map != null && map.containsKey(type);
    }

    public static void remove(Level level, MouseAnchorType<?> type) {
        if (level instanceof ServerLevel serverLevel) {
            LevelAnchorSavedData.get(serverLevel).remove(type);
            syncLevelRemoval(serverLevel, type);
            return;
        }
        Map<MouseAnchorType<?>, Object> map = CLIENT_LEVEL_ANCHORS.get(level);
        if (map != null) map.remove(type);
    }

    @SuppressWarnings({ "rawtypes" })
    public static void flush(Level level) {
        if (!(level instanceof ServerLevel serverLevel)) return;
        LevelAnchorSavedData            data = LevelAnchorSavedData.get(serverLevel);
        Map<MouseAnchorType<?>, Object> map  = data.getLoadedAnchors();
        if (map.isEmpty()) return;

        boolean dirty = false;
        for (var entry : map.entrySet()) {
            MouseAnchorType type = entry.getKey();
            if (type.isPersistent()) dirty = true;
            syncLevelInstance(serverLevel, type, entry.getValue());
        }
        if (dirty) data.setDirty();
    }

    public static <T> void sync(Level level, MouseAnchorType<T> type) {
        if (!(level instanceof ServerLevel serverLevel)) return;
        LevelAnchorSavedData data = LevelAnchorSavedData.get(serverLevel);
        if (!data.has(type)) {
            syncLevelRemoval(serverLevel, type);
            return;
        }
        syncLevelInstance(serverLevel, type, data.get(type));
    }

    @SuppressWarnings("unchecked")
    public static <T> void applySync(Level level, MouseAnchorType<T> type, boolean removed, CompoundTag data) {
        Map<MouseAnchorType<?>, Object> map = getOrCreateClientLevelMap(level);
        if (removed) {
            map.remove(type);
            return;
        }
        T instance = (T) map.get(type);
        if (instance == null) {
            instance = type.createDefault();
            map.put(type, instance);
        }
        type.read(instance, data);
    }

    @SuppressWarnings("unchecked")
    public static <T> T get(LevelChunk chunk, MouseAnchorType<T> type) {
        MouseAnchorHolder               holder = (MouseAnchorHolder) chunk;
        Map<MouseAnchorType<?>, Object> map    = holder.mousecore$getOrCreateAnchors();

        Object cached = map.get(type);
        if (cached != null) return (T) cached;

        T instance = type.createDefault();
        if (type.isPersistent()) {
            CompoundTag raw = CHUNK_RAW_ANCHORS.get(chunk);
            if (raw != null && raw.contains(type.getId().toString(), Tag.TAG_COMPOUND)) {
                type.read(instance, raw.getCompound(type.getId().toString()));
            }
        }
        map.put(type, instance);
        return instance;
    }

    @SuppressWarnings("unchecked")
    public static <T> VariableValue<T> getIfPresent(LevelChunk chunk, MouseAnchorType<T> type) {
        MouseAnchorHolder               holder = (MouseAnchorHolder) chunk;
        Map<MouseAnchorType<?>, Object> map    = holder.mousecore$getAnchorsOrNull();
        if (map != null) {
            Object cached = map.get(type);
            if (cached != null) return VariableValue.create((T) cached);
        }
        if (type.isPersistent()) {
            CompoundTag raw = CHUNK_RAW_ANCHORS.get(chunk);
            if (raw != null && raw.contains(type.getId().toString(), Tag.TAG_COMPOUND)) {
                return VariableValue.create(get(chunk, type));
            }
        }
        return VariableValue.create();
    }

    public static boolean has(LevelChunk chunk, MouseAnchorType<?> type) {
        MouseAnchorHolder               holder = (MouseAnchorHolder) chunk;
        Map<MouseAnchorType<?>, Object> map    = holder.mousecore$getAnchorsOrNull();
        if (map != null && map.containsKey(type)) return true;
        if (type.isPersistent()) {
            CompoundTag raw = CHUNK_RAW_ANCHORS.get(chunk);
            return raw != null && raw.contains(type.getId().toString(), Tag.TAG_COMPOUND);
        }
        return false;
    }

    public static void remove(LevelChunk chunk, MouseAnchorType<?> type) {
        MouseAnchorHolder               holder = (MouseAnchorHolder) chunk;
        Map<MouseAnchorType<?>, Object> map    = holder.mousecore$getAnchorsOrNull();
        if (map != null) map.remove(type);
        if (type.isPersistent()) {
            CompoundTag raw = CHUNK_RAW_ANCHORS.get(chunk);
            if (raw != null) {
                raw.remove(type.getId().toString());
                if (raw.isEmpty()) CHUNK_RAW_ANCHORS.remove(chunk);
            }
            chunk.setUnsaved(true);
        }
        syncChunkRemoval(chunk, type);
    }

    @SuppressWarnings({ "rawtypes" })
    public static void flush(LevelChunk chunk) {
        MouseAnchorHolder               holder = (MouseAnchorHolder) chunk;
        Map<MouseAnchorType<?>, Object> map    = holder.mousecore$getAnchorsOrNull();
        if (map == null || map.isEmpty()) return;

        boolean isServer = !chunk.getLevel().isClientSide();
        boolean dirty    = false;
        for (var entry : map.entrySet()) {
            MouseAnchorType type  = entry.getKey();
            Object          value = entry.getValue();
            if (type.isPersistent()) dirty = true;
            if (isServer) syncChunkInstance(chunk, type, value);
        }
        if (dirty && isServer) chunk.setUnsaved(true);
    }

    public static <T> void sync(LevelChunk chunk, MouseAnchorType<T> type) {
        if (chunk.getLevel().isClientSide()) return;
        if (!has(chunk, type)) {
            syncChunkRemoval(chunk, type);
            return;
        }
        syncChunkInstance(chunk, type, get(chunk, type));
    }

    public static void syncAll(LevelChunk chunk, ServerPlayer target) {
        if (target.connection == null) return;
        for (MouseAnchorType<?> type : MouseAnchorType.all()) {
            if (has(chunk, type)) {
                syncChunkTyped(chunk, target, type);
            }
        }
    }

    @SuppressWarnings("unchecked")
    public static <T> void applySync(LevelChunk chunk, MouseAnchorType<T> type, boolean removed, CompoundTag data) {
        MouseAnchorHolder holder = (MouseAnchorHolder) chunk;
        if (removed) {
            Map<MouseAnchorType<?>, Object> map = holder.mousecore$getAnchorsOrNull();
            if (map != null) map.remove(type);
            return;
        }
        Map<MouseAnchorType<?>, Object> map      = holder.mousecore$getOrCreateAnchors();
        T                               instance = (T) map.get(type);
        if (instance == null) {
            instance = type.createDefault();
            map.put(type, instance);
        }
        type.read(instance, data);
    }

    public static void readChunkAnchors(LevelChunk chunk, CompoundTag chunkTag) {
        if (chunkTag.contains(CHUNK_ANCHORS_KEY, Tag.TAG_COMPOUND)) {
            CompoundTag data = chunkTag.getCompound(CHUNK_ANCHORS_KEY);
            if (!data.isEmpty()) {
                CHUNK_RAW_ANCHORS.put(chunk, data.copy());
            }
        }
    }

    @SuppressWarnings({ "rawtypes" })
    public static void writeChunkAnchors(LevelChunk chunk, CompoundTag chunkTag) {
        CompoundTag                     raw    = CHUNK_RAW_ANCHORS.get(chunk);
        MouseAnchorHolder               holder = (MouseAnchorHolder) chunk;
        Map<MouseAnchorType<?>, Object> map    = holder.mousecore$getAnchorsOrNull();

        if ((raw == null || raw.isEmpty()) && (map == null || map.isEmpty())) return;

        CompoundTag out = raw != null ? raw.copy() : new CompoundTag();
        if (map != null) {
            for (var entry : map.entrySet()) {
                MouseAnchorType type = entry.getKey();
                if (!type.isPersistent()) continue;
                String      key       = type.getId().toString();
                CompoundTag anchorTag = new CompoundTag();
                type.write(entry.getValue(), anchorTag);
                if (anchorTag.isEmpty()) out.remove(key);
                else out.put(key, anchorTag);
            }
        }
        if (!out.isEmpty()) {
            chunkTag.put(CHUNK_ANCHORS_KEY, out);
        }
    }

    public static <T> T get(ItemStack stack, MouseAnchorType<T> type) {
        T instance = type.createDefault();
        type.getNbtScope().on(stack).ifPresent(tag -> type.read(instance, tag));
        return instance;
    }

    public static <T> VariableValue<T> getIfPresent(ItemStack stack, MouseAnchorType<T> type) {
        if (!type.getNbtScope().on(stack).exists()) return VariableValue.create();
        return VariableValue.create(get(stack, type));
    }

    public static boolean has(ItemStack stack, MouseAnchorType<?> type) {
        return type.getNbtScope().on(stack).exists();
    }

    public static <T> void set(ItemStack stack, MouseAnchorType<T> type, T value) {
        type.getNbtScope().on(stack).edit(tag -> {
            clearTag(tag);
            type.write(value, tag);
        }, true);
    }

    public static <T> void update(ItemStack stack, MouseAnchorType<T> type, Consumer<T> updater) {
        T instance = get(stack, type);
        updater.accept(instance);
        set(stack, type, instance);
    }

    public static void remove(ItemStack stack, MouseAnchorType<?> type) {
        type.getNbtScope().on(stack).removeScope();
    }

    public static void onPlayerClone(Player oldPlayer, Player newPlayer, boolean wasDeath) {
        if (wasDeath) {
            for (MouseAnchorType<?> type : MouseAnchorType.all()) {
                if (!type.isCopyOnDeath() && type.isPersistent()) {
                    NbtProcessor<Player> proc = type.getNbtScope().on(newPlayer);
                    if (proc.exists()) proc.removeScope();
                }
            }
        }

        MouseAnchorHolder               oldHolder = (MouseAnchorHolder) oldPlayer;
        Map<MouseAnchorType<?>, Object> oldMap    = oldHolder.mousecore$getAnchorsOrNull();
        if (oldMap != null && !oldMap.isEmpty()) {
            MouseAnchorHolder newHolder = (MouseAnchorHolder) newPlayer;
            for (var entry : oldMap.entrySet()) {
                MouseAnchorType<?> type = entry.getKey();
                if (!type.isPersistent() && (!wasDeath || type.isCopyOnDeath())) {
                    newHolder.mousecore$getOrCreateAnchors().put(type, entry.getValue());
                }
            }
        }
    }

    private static <T> void syncEntityTyped(ServerPlayer player, MouseAnchorType<T> type) {
        syncEntityInstance(player, type, get(player, type));
    }

    private static <T> void syncEntityInstance(Entity entity, MouseAnchorType<T> type, T value) {
        if (entity.level().isClientSide()) return;
        CompoundTag tag = new CompoundTag();
        type.write(value, tag);
        sendEntityPacket(entity, new SyncEntityAnchorPacket(entity.getId(), type.getId(), false, tag));
    }

    private static void syncEntityRemoval(Entity entity, MouseAnchorType<?> type) {
        if (entity.level().isClientSide()) return;
        sendEntityPacket(entity, new SyncEntityAnchorPacket(entity.getId(), type.getId(), true, new CompoundTag()));
    }

    private static void sendEntityPacket(Entity entity, SyncEntityAnchorPacket packet) {
        if (entity instanceof ServerPlayer player) {
            if (player.connection != null) {
                MousePackets.SYNC_ENTITY_ANCHOR.sendToPlayer(player, packet);
            }
        } else if (entity.level() instanceof ServerLevel serverLevel) {
            List<ServerPlayer> tracking = serverLevel.getChunkSource().chunkMap.getPlayers(entity.chunkPosition(), false);
            for (ServerPlayer viewer : tracking) {
                if (viewer.connection != null) {
                    MousePackets.SYNC_ENTITY_ANCHOR.sendToPlayer(viewer, packet);
                }
            }
        }
    }

    private static <T> void syncBlockEntityTyped(BlockEntity be, ServerPlayer target, MouseAnchorType<T> type) {
        CompoundTag tag = new CompoundTag();
        type.write(get(be, type), tag);
        MousePackets.SYNC_BLOCK_ENTITY_ANCHOR.sendToPlayer(target, new SyncBlockEntityAnchorPacket(be.getBlockPos(), type.getId(), false, tag));
    }

    private static <T> void syncBlockEntityInstance(BlockEntity be, MouseAnchorType<T> type, T value) {
        if (!(be.getLevel() instanceof ServerLevel serverLevel)) return;
        CompoundTag tag = new CompoundTag();
        type.write(value, tag);
        SyncBlockEntityAnchorPacket packet   = new SyncBlockEntityAnchorPacket(be.getBlockPos(), type.getId(), false, tag);
        List<ServerPlayer>          tracking = serverLevel.getChunkSource().chunkMap.getPlayers(new ChunkPos(be.getBlockPos()), false);
        for (ServerPlayer viewer : tracking) {
            if (viewer.connection != null) {
                MousePackets.SYNC_BLOCK_ENTITY_ANCHOR.sendToPlayer(viewer, packet);
            }
        }
    }

    private static void syncBlockEntityRemoval(BlockEntity be, MouseAnchorType<?> type) {
        if (!(be.getLevel() instanceof ServerLevel serverLevel)) return;
        SyncBlockEntityAnchorPacket packet   = new SyncBlockEntityAnchorPacket(be.getBlockPos(), type.getId(), true, new CompoundTag());
        List<ServerPlayer>          tracking = serverLevel.getChunkSource().chunkMap.getPlayers(new ChunkPos(be.getBlockPos()), false);
        for (ServerPlayer viewer : tracking) {
            if (viewer.connection != null) {
                MousePackets.SYNC_BLOCK_ENTITY_ANCHOR.sendToPlayer(viewer, packet);
            }
        }
    }

    private static <T> void syncLevelTyped(ServerLevel level, ServerPlayer target, MouseAnchorType<T> type, LevelAnchorSavedData data) {
        CompoundTag tag = new CompoundTag();
        type.write(data.get(type), tag);
        MousePackets.SYNC_LEVEL_ANCHOR.sendToPlayer(target, new SyncLevelAnchorPacket(level.dimension().location(), type.getId(), false, tag));
    }

    private static <T> void syncLevelInstance(ServerLevel level, MouseAnchorType<T> type, T value) {
        CompoundTag tag = new CompoundTag();
        type.write(value, tag);
        SyncLevelAnchorPacket packet = new SyncLevelAnchorPacket(level.dimension().location(), type.getId(), false, tag);
        for (ServerPlayer player : level.players()) {
            if (player.connection != null) {
                MousePackets.SYNC_LEVEL_ANCHOR.sendToPlayer(player, packet);
            }
        }
    }

    private static void syncLevelRemoval(ServerLevel level, MouseAnchorType<?> type) {
        SyncLevelAnchorPacket packet = new SyncLevelAnchorPacket(level.dimension().location(), type.getId(), true, new CompoundTag());
        for (ServerPlayer player : level.players()) {
            if (player.connection != null) {
                MousePackets.SYNC_LEVEL_ANCHOR.sendToPlayer(player, packet);
            }
        }
    }

    private static <T> void syncChunkTyped(LevelChunk chunk, ServerPlayer target, MouseAnchorType<T> type) {
        CompoundTag tag = new CompoundTag();
        type.write(get(chunk, type), tag);
        MousePackets.SYNC_CHUNK_ANCHOR.sendToPlayer(target, new SyncChunkAnchorPacket(chunk.getPos(), type.getId(), false, tag));
    }

    private static <T> void syncChunkInstance(LevelChunk chunk, MouseAnchorType<T> type, T value) {
        if (!(chunk.getLevel() instanceof ServerLevel serverLevel)) return;
        CompoundTag tag = new CompoundTag();
        type.write(value, tag);
        SyncChunkAnchorPacket packet   = new SyncChunkAnchorPacket(chunk.getPos(), type.getId(), false, tag);
        List<ServerPlayer>    tracking = serverLevel.getChunkSource().chunkMap.getPlayers(chunk.getPos(), false);
        for (ServerPlayer viewer : tracking) {
            if (viewer.connection != null) {
                MousePackets.SYNC_CHUNK_ANCHOR.sendToPlayer(viewer, packet);
            }
        }
    }

    private static void syncChunkRemoval(LevelChunk chunk, MouseAnchorType<?> type) {
        if (!(chunk.getLevel() instanceof ServerLevel serverLevel)) return;
        SyncChunkAnchorPacket packet   = new SyncChunkAnchorPacket(chunk.getPos(), type.getId(), true, new CompoundTag());
        List<ServerPlayer>    tracking = serverLevel.getChunkSource().chunkMap.getPlayers(chunk.getPos(), false);
        for (ServerPlayer viewer : tracking) {
            if (viewer.connection != null) {
                MousePackets.SYNC_CHUNK_ANCHOR.sendToPlayer(viewer, packet);
            }
        }
    }

    public static void syncAll(Entity entity, ServerPlayer target) {
        if (target.connection == null) return;
        for (MouseAnchorType<?> type : MouseAnchorType.all()) {
            if (has(entity, type)) {
                syncEntityTyped(entity, target, type);
            }
        }
    }

    private static <T> void syncEntityTyped(Entity entity, ServerPlayer target, MouseAnchorType<T> type) {
        CompoundTag tag = new CompoundTag();
        type.write(get(entity, type), tag);
        MousePackets.SYNC_ENTITY_ANCHOR.sendToPlayer(target, new SyncEntityAnchorPacket(entity.getId(), type.getId(), false, tag));
    }

    private static Map<MouseAnchorType<?>, Object> getOrCreateClientLevelMap(Level level) {
        synchronized (CLIENT_LEVEL_ANCHORS) {
            return CLIENT_LEVEL_ANCHORS.computeIfAbsent(level, l -> new ConcurrentHashMap<>());
        }
    }

    private static NbtProcessor<?> processorFor(Entity entity, MouseAnchorType<?> type) {
        return entity instanceof Player player ? type.getNbtScope().on(player) : type.getNbtScope().on(entity);
    }

    private static void clearTag(CompoundTag tag) {
        if (!tag.isEmpty()) for (String key : List.copyOf(tag.getAllKeys())) tag.remove(key);
    }
}