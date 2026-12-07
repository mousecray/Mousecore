/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.minecraft.nbt;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;
import ru.mousecray.mousecore.api.utils.MouseStaticData;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Defines a hierarchical NBT container path inside a target's root {@link CompoundTag}.
 * <p>
 * Standard scopes follow the conflict-free hierarchy:
 * {@code <root> -> "mousecore" -> <modId> -> [optional sub-containers]}.
 * Raw root-level access is only available explicitly via {@link #unsafeRoot()}.
 */
public final class NbtBox {
    public static final String LIBRARY_CONTAINER_KEY = MouseStaticData.MOUSECORE_MOD_ID;

    private static final NbtBox ROOT = new NbtBox(List.of(), null, null);

    private final           List<String> path;
    @Nullable private final String       markerKey;
    @Nullable private final String       markerValue;

    private NbtBox(List<String> path, @Nullable String markerKey, @Nullable String markerValue) {
        this.path = List.copyOf(path);
        this.markerKey = markerKey;
        this.markerValue = markerValue;
    }

    /**
     * Creates the default container scope for a mod:
     * {@code <root> -> "mousecore" -> <modId>}.
     *
     * @param modId the consuming mod identifier
     */
    public static NbtBox forMod(String modId) {
        return new NbtBox(buildPath(modId), null, null);
    }

    /**
     * Creates a named sub-container scope inside a mod's namespace:
     * {@code <root> -> "mousecore" -> <modId> -> <container> -> [subContainers...]}.
     *
     * @param modId         the consuming mod identifier
     * @param container     primary sub-container name inside the mod's tag
     * @param subContainers optional deeper nested container names
     */
    public static NbtBox forMod(String modId, String container, String... subContainers) {
        List<String> segments = buildPath(modId);
        segments.add(requireNonBlank(container, "Container name"));
        if (subContainers != null) {
            for (String sub : subContainers) {
                segments.add(requireNonBlank(sub, "Sub-container name"));
            }
        }
        return new NbtBox(segments, null, null);
    }

    /**
     * Returns a builder for a mod's default scope ({@code <root> -> "mousecore" -> <modId>}).
     */
    public static Builder builder(String modId) {
        return new Builder(buildPath(modId));
    }

    /**
     * Returns a builder for a named sub-container inside a mod's namespace
     * ({@code <root> -> "mousecore" -> <modId> -> <container> -> ...}).
     */
    public static Builder builder(String modId, String container, String... subContainers) {
        return new Builder(forMod(modId, container, subContainers).path);
    }

    /**
     * Explicitly returns a scope pointing directly to the target's root {@link CompoundTag}
     * bypassing the {@code "mousecore" -> <modId>} hierarchy.
     * Use only when reading or modifying vanilla or external root-level NBT tags.
     */
    public static NbtBox unsafeRoot() { return ROOT; }

    /**
     * Creates a nested child scope under this scope.
     */
    public NbtBox child(String... subContainers) {
        if (subContainers == null || subContainers.length == 0) return this;
        List<String> combined = new ArrayList<>(path.size() + subContainers.length);
        combined.addAll(path);
        for (String sub : subContainers) combined.add(requireNonBlank(sub, "Sub-container name"));
        return new NbtBox(combined, null, null);
    }

    // --- Target bindings ---

    public NbtProcessor<ItemStack> on(ItemStack stack)        { return new NbtProcessor<>(stack, NbtTarget.ITEM_STACK, this); }
    public NbtProcessor<Player> on(Player player)             { return new NbtProcessor<>(player, NbtTarget.PLAYER, this); }
    public NbtProcessor<Entity> on(Entity entity)             { return new NbtProcessor<>(entity, NbtTarget.ENTITY, this); }
    public NbtProcessor<BlockEntity> on(BlockEntity be)       { return new NbtProcessor<>(be, NbtTarget.BLOCK_ENTITY, this); }
    public NbtProcessor<CompoundTag> on(CompoundTag tag)      { return new NbtProcessor<>(tag, NbtTarget.COMPOUND, this); }
    public <T> NbtProcessor<T> on(T obj, NbtTarget<T> target) { return new NbtProcessor<>(obj, target, this); }
    public <T> NbtProcessor<T> onAny(T obj)                   { return new NbtProcessor<>(obj, NbtTarget.Registry.resolve(obj), this); }

    // --- Internal navigation ---

    public boolean isRoot()                { return path.isEmpty(); }
    public List<String> getPath()          { return path; }
    public boolean hasMarker()             { return markerKey != null && markerValue != null; }
    @Nullable public String getMarkerKey() { return markerKey; }

    public boolean matchesMarker(CompoundTag tag) {
        if (!hasMarker()) return true;
        return tag.contains(markerKey, Tag.TAG_STRING) && tag.getString(markerKey).equals(markerValue);
    }

    public boolean isLogicallyEmpty(CompoundTag tag) {
        if (tag.isEmpty()) return true;
        return hasMarker() && tag.size() == 1 && matchesMarker(tag);
    }

    @Nullable
    CompoundTag resolveOrNull(CompoundTag base) {
        CompoundTag current = base;
        for (String segment : path) {
            if (!current.contains(segment, Tag.TAG_COMPOUND)) return null;
            current = current.getCompound(segment);
        }
        return matchesMarker(current) ? current : null;
    }

    CompoundTag resolveOrCreate(CompoundTag base) {
        CompoundTag current = base;
        for (int i = 0; i < path.size(); i++) {
            String      segment = path.get(i);
            boolean     isLeaf  = (i == path.size() - 1);
            CompoundTag next;
            if (current.contains(segment, Tag.TAG_COMPOUND)) {
                next = current.getCompound(segment);
                if (isLeaf && hasMarker() && !matchesMarker(next)) {
                    next = new CompoundTag();
                    next.putString(markerKey, markerValue);
                    current.put(segment, next);
                }
            } else {
                next = new CompoundTag();
                if (isLeaf && hasMarker()) next.putString(markerKey, markerValue);
                current.put(segment, next);
            }
            current = next;
        }
        if (path.isEmpty() && hasMarker() && !matchesMarker(current)) {
            current.putString(markerKey, markerValue);
        }
        return current;
    }

    private static List<String> buildPath(String modId) {
        List<String> segments = new ArrayList<>(4);
        segments.add(LIBRARY_CONTAINER_KEY);
        segments.add(requireNonBlank(modId, "Mod ID"));
        return segments;
    }

    private static String requireNonBlank(String value, String label) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException(label + " must not be null or blank.");
        return value;
    }

    public static final class Builder {
        private final     List<String> path;
        @Nullable private String       markerKey;
        @Nullable private String       markerValue;

        private Builder(List<String> path) {
            this.path = path;
        }

        /**
         * Configures an optional marker entry inside the leaf container tag (legacy ContainerName pattern).
         */
        public Builder marker(String key, String value) {
            markerKey = Objects.requireNonNull(key);
            markerValue = Objects.requireNonNull(value);
            return this;
        }

        public NbtBox build() {
            return new NbtBox(path, markerKey, markerValue);
        }
    }
}