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
import net.minecraft.world.level.saveddata.SavedData;
import ru.mousecray.mousecore.api.anno.MethodReturnsNonnullByDefault;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@ParametersAreNonnullByDefault
@MethodReturnsNonnullByDefault
public final class LevelAnchorSavedData extends SavedData {
    private static final String DATA_NAME = "mousecore_anchors";

    private final Map<MouseAnchorType<?>, Object> anchors    = new ConcurrentHashMap<>();
    private final Map<String, CompoundTag>        pendingRaw = new ConcurrentHashMap<>();

    public LevelAnchorSavedData() { }

    public static LevelAnchorSavedData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(LevelAnchorSavedData::load, LevelAnchorSavedData::new, DATA_NAME);
    }

    public static LevelAnchorSavedData load(CompoundTag root) {
        LevelAnchorSavedData data = new LevelAnchorSavedData();
        for (String key : root.getAllKeys()) {
            if (root.contains(key, Tag.TAG_COMPOUND)) {
                data.pendingRaw.put(key, root.getCompound(key).copy());
            }
        }
        return data;
    }

    @Override @SuppressWarnings({ "rawtypes" })
    public CompoundTag save(CompoundTag root) {
        for (Map.Entry<String, CompoundTag> entry : pendingRaw.entrySet()) {
            root.put(entry.getKey(), entry.getValue().copy());
        }
        for (Map.Entry<MouseAnchorType<?>, Object> entry : anchors.entrySet()) {
            MouseAnchorType type = entry.getKey();
            if (!type.isPersistent()) continue;
            CompoundTag tag = new CompoundTag();
            type.write(entry.getValue(), tag);
            if (!tag.isEmpty()) {
                root.put(type.getId().toString(), tag);
            }
        }
        return root;
    }

    public Map<MouseAnchorType<?>, Object> getLoadedAnchors() {
        return anchors;
    }

    public boolean has(MouseAnchorType<?> type) {
        return anchors.containsKey(type) || (type.isPersistent() && pendingRaw.containsKey(type.getId().toString()));
    }

    @SuppressWarnings("unchecked")
    public <T> T get(MouseAnchorType<T> type) {
        Object cached = anchors.get(type);
        if (cached != null) return (T) cached;

        T instance = type.createDefault();
        if (type.isPersistent()) {
            CompoundTag raw = pendingRaw.remove(type.getId().toString());
            if (raw != null) type.read(instance, raw);
        }
        anchors.put(type, instance);
        return instance;
    }

    public void remove(MouseAnchorType<?> type) {
        boolean changed = anchors.remove(type) != null;
        if (type.isPersistent() && pendingRaw.remove(type.getId().toString()) != null) {
            changed = true;
        }
        if (changed) setDirty();
    }
}