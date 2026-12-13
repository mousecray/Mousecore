/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.minecraft.achor;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import ru.mousecray.mousecore.api.VariableValue;
import ru.mousecray.mousecore.api.minecraft.nbt.NbtProcessor;

import java.util.List;
import java.util.Map;

public final class MouseAnchors {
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
    }

    @SuppressWarnings({ "rawtypes" })
    public static void flush(Entity entity) {
        MouseAnchorHolder               holder = (MouseAnchorHolder) entity;
        Map<MouseAnchorType<?>, Object> map    = holder.mousecore$getAnchorsOrNull();
        if (map == null || map.isEmpty()) return;

        for (var entry : map.entrySet()) {
            MouseAnchorType type = entry.getKey();
            if (!type.isPersistent()) continue;

            Object value = entry.getValue();
            processorFor(entity, type).edit(tag -> {
                clearTag(tag);
                type.write(value, tag);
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
        if (type.isPersistent()) type.getNbtScope().on(be).removeScope();
    }

    @SuppressWarnings({ "rawtypes" })
    public static void flush(BlockEntity be) {
        MouseAnchorHolder               holder = (MouseAnchorHolder) be;
        Map<MouseAnchorType<?>, Object> map    = holder.mousecore$getAnchorsOrNull();
        if (map == null || map.isEmpty()) return;

        for (var entry : map.entrySet()) {
            MouseAnchorType type = entry.getKey();
            if (!type.isPersistent()) continue;

            Object value = entry.getValue();
            type.getNbtScope().on(be).edit(tag -> {
                clearTag(tag);
                type.write(value, tag);
            }, true);
        }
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

    private static NbtProcessor<?> processorFor(Entity entity, MouseAnchorType<?> type) {
        return entity instanceof Player player ? type.getNbtScope().on(player) : type.getNbtScope().on(entity);
    }

    private static void clearTag(CompoundTag tag) {
        if (!tag.isEmpty()) for (String key : List.copyOf(tag.getAllKeys())) tag.remove(key);
    }
}