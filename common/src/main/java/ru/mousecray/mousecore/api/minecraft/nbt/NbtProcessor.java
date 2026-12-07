/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.minecraft.nbt;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import org.jetbrains.annotations.Nullable;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.UnaryOperator;

/**
 * Lightweight handle bound to a target object and an {@link NbtBox}.
 * All standard read/write operations target the scoped internal container;
 * root-level access requires explicit methods such as {@link #asRoot()}, {@link #getRootTag()}, or {@link #editRoot(Consumer)}.
 *
 * @param <T> the bound target type
 */
public class NbtProcessor<T> {
    private final WeakReference<T> ref;
    private final NbtTarget<T>     target;
    private final NbtBox           scope;

    NbtProcessor(T targetObject, NbtTarget<T> target, NbtBox scope) {
        ref = new WeakReference<>(targetObject);
        this.target = target;
        this.scope = scope;
    }

    public boolean isValid() {
        T obj = ref.get();
        return obj != null && target.isValid(obj);
    }

    /**
     * Checks whether the scoped container exists without allocating any tags.
     */
    public boolean exists() {
        return getTag().isPresent();
    }

    // --- Scoped container operations (default) ---

    /**
     * Returns the scoped {@link CompoundTag} for reading without allocating empty tags.
     */
    public Optional<CompoundTag> getTag() {
        T obj = ref.get();
        if (obj == null || !target.isValid(obj)) return Optional.empty();
        CompoundTag base = target.getTag(obj);
        if (base == null) return Optional.empty();
        return Optional.ofNullable(scope.resolveOrNull(base));
    }

    /**
     * Returns or creates the scoped {@link CompoundTag}.
     */
    public CompoundTag getOrCreateTag() {
        T obj = ref.get();
        if (obj == null || !target.isValid(obj)) return new CompoundTag();
        CompoundTag base = target.getOrCreateTag(obj);
        return scope.resolveOrCreate(base);
    }

    /**
     * Invokes the reader only if the scoped container already exists.
     */
    public void ifPresent(Consumer<CompoundTag> reader) {
        getTag().ifPresent(reader);
    }

    /**
     * Edits the scoped container, marks the target dirty, and cleans up empty tags afterward.
     */
    public void edit(Consumer<CompoundTag> editor) {
        edit(editor, true);
    }

    public void edit(Consumer<CompoundTag> editor, boolean cleanupIfEmpty) {
        T obj = ref.get();
        if (obj == null || !target.isValid(obj)) return;
        CompoundTag tag = scope.resolveOrCreate(target.getOrCreateTag(obj));
        editor.accept(tag);
        target.markDirty(obj);
        if (cleanupIfEmpty) {
            cleanupIfEmpty();
        }
    }

    // --- Explicit root-level operations ---

    /**
     * Explicitly returns the target's root {@link CompoundTag} without allocating if absent.
     */
    public Optional<CompoundTag> getRootTag() {
        T obj = ref.get();
        if (obj == null || !target.isValid(obj)) return Optional.empty();
        return Optional.ofNullable(target.getTag(obj));
    }

    /**
     * Explicitly returns or creates the target's root {@link CompoundTag}.
     */
    public CompoundTag getOrCreateRootTag() {
        T obj = ref.get();
        if (obj == null || !target.isValid(obj)) return new CompoundTag();
        return target.getOrCreateTag(obj);
    }

    /**
     * Explicitly edits the target's root {@link CompoundTag} outside any container scope.
     */
    public void editRoot(Consumer<CompoundTag> editor) {
        T obj = ref.get();
        if (obj == null || !target.isValid(obj)) return;
        CompoundTag root = target.getOrCreateTag(obj);
        editor.accept(root);
        target.clearTagIfEmpty(obj);
        target.markDirty(obj);
    }

    /**
     * Returns a handle bound directly to the target's root {@link CompoundTag}.
     */
    public NbtProcessor<T> asRoot() {
        return new NbtProcessor<>(ref.get(), target, NbtBox.unsafeRoot());
    }

    // --- Typed key access ---

    public <V> boolean has(NbtKey<V> key) {
        return getTag().map(key::has).orElse(false);
    }

    public <V> V get(NbtKey<V> key) {
        return getTag().map(key::get).orElseGet(key::defaultValue);
    }

    public <V> void set(NbtKey<V> key, @Nullable V value) {
        if (value == null) {
            remove(key);
            return;
        }
        edit(tag -> key.set(tag, value));
    }

    public <V> void update(NbtKey<V> key, UnaryOperator<V> updater) {
        V updated = updater.apply(get(key));
        set(key, updated);
    }

    public void remove(NbtKey<?> key) {
        remove(key.name());
    }

    public void remove(String key) {
        T obj = ref.get();
        if (obj == null || !target.isValid(obj)) return;
        CompoundTag base = target.getTag(obj);
        if (base == null) return;
        CompoundTag tag = scope.resolveOrNull(base);
        if (tag != null && tag.contains(key)) {
            tag.remove(key);
            target.markDirty(obj);
            cleanupIfEmpty();
        }
    }

    // --- Direct primitive helpers ---

    public int getInt(String key, int def) {
        return getTag().filter(t -> t.contains(key, Tag.TAG_ANY_NUMERIC)).map(t -> t.getInt(key)).orElse(def);
    }

    public void putInt(String key, int value) {
        edit(t -> t.putInt(key, value), false);
    }

    public String getString(String key, String def) {
        return getTag().filter(t -> t.contains(key, Tag.TAG_STRING)).map(t -> t.getString(key)).orElse(def);
    }

    public void putString(String key, String value) {
        edit(t -> t.putString(key, value), false);
    }

    public boolean getBoolean(String key, boolean def) {
        return getTag().filter(t -> t.contains(key, Tag.TAG_BYTE)).map(t -> t.getBoolean(key)).orElse(def);
    }

    public void putBoolean(String key, boolean value) {
        edit(t -> t.putBoolean(key, value), false);
    }

    @Nullable
    public UUID getUuid(String key) {
        return getTag().filter(t -> t.hasUUID(key)).map(t -> t.getUUID(key)).orElse(null);
    }

    public void putUuid(String key, UUID value) {
        edit(t -> t.putUUID(key, value), false);
    }

    // --- Cleanup ---

    /**
     * Removes the scoped container and prunes any empty parent containers (including detaching an empty ItemStack tag).
     */
    public void removeScope() {
        T obj = ref.get();
        if (obj == null || !target.isValid(obj)) return;
        CompoundTag base = target.getTag(obj);
        if (base == null) return;

        List<String> path = scope.getPath();
        if (path.isEmpty()) {
            base.getAllKeys().clear();
            target.clearTagIfEmpty(obj);
            target.markDirty(obj);
            return;
        }

        List<CompoundTag> chain   = new ArrayList<>(path.size());
        CompoundTag       current = base;
        for (String segment : path) {
            if (!current.contains(segment, Tag.TAG_COMPOUND)) return;
            chain.add(current);
            current = current.getCompound(segment);
        }

        for (int i = path.size() - 1; i >= 0; i--) {
            CompoundTag parent = chain.get(i);
            String      key    = path.get(i);
            if (i == path.size() - 1 || parent.getCompound(key).isEmpty()) {
                parent.remove(key);
            } else {
                break;
            }
        }
        target.clearTagIfEmpty(obj);
        target.markDirty(obj);
    }

    /**
     * Removes the scoped container if it has no user data (ignoring an optional marker)
     * and prunes empty parent tags up to the target root.
     */
    public void cleanupIfEmpty() {
        T obj = ref.get();
        if (obj == null || !target.isValid(obj)) return;
        CompoundTag base = target.getTag(obj);
        if (base == null) return;

        boolean      changed = false;
        List<String> path    = scope.getPath();

        if (path.isEmpty()) {
            if (scope.isLogicallyEmpty(base)) {
                if (scope.hasMarker() && !base.isEmpty()) {
                    base.remove(scope.getMarkerKey());
                    changed = true;
                }
                if (base.isEmpty()) {
                    target.clearTagIfEmpty(obj);
                    changed = true;
                }
            }
        } else {
            List<CompoundTag> chain = new ArrayList<>(path.size() + 1);
            chain.add(base);
            CompoundTag current = base;
            for (String segment : path) {
                if (!current.contains(segment, Tag.TAG_COMPOUND)) return;
                current = current.getCompound(segment);
                chain.add(current);
            }

            CompoundTag leaf = chain.get(chain.size() - 1);
            if (scope.isLogicallyEmpty(leaf)) {
                for (int i = path.size() - 1; i >= 0; i--) {
                    CompoundTag parent = chain.get(i);
                    String      key    = path.get(i);
                    CompoundTag child  = chain.get(i + 1);
                    boolean     empty  = (i == path.size() - 1) ? scope.isLogicallyEmpty(child) : child.isEmpty();
                    if (empty) {
                        parent.remove(key);
                        changed = true;
                    } else break;
                }
            }
            if (base.isEmpty()) {
                target.clearTagIfEmpty(obj);
                changed = true;
            }
        }

        if (changed) target.markDirty(obj);
    }

    // --- Pipelines & sub-scopes ---

    public <P> P as(Function<NbtProcessor<T>, P> factory) { return factory.apply(this); }
    public NbtProcessor<T> sub(String... subPath)         { return new NbtProcessor<>(ref.get(), target, scope.child(subPath)); }
}