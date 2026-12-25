/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.minecraft.achor;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import ru.mousecray.mousecore.api.minecraft.nbt.MouseNbt;
import ru.mousecray.mousecore.api.minecraft.nbt.NbtBox;

import javax.annotation.Nullable;
import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiConsumer;
import java.util.function.Supplier;

public final class MouseAnchorType<T> {
    private static final Map<ResourceLocation, MouseAnchorType<?>> REGISTRY = new ConcurrentHashMap<>();

    private final ResourceLocation           id;
    private final NbtBox                     nbtScope;
    private final Supplier<T>                factory;
    private final BiConsumer<T, CompoundTag> reader;
    private final BiConsumer<T, CompoundTag> writer;
    private final boolean                    persistent;
    private final boolean                    copyOnDeath;

    private MouseAnchorType(
            ResourceLocation id,
            NbtBox nbtScope,
            Supplier<T> factory,
            BiConsumer<T, CompoundTag> reader,
            BiConsumer<T, CompoundTag> writer,
            boolean persistent,
            boolean copyOnDeath
    ) {
        this.id = id;
        this.nbtScope = nbtScope;
        this.factory = factory;
        this.reader = reader;
        this.writer = writer;
        this.persistent = persistent;
        this.copyOnDeath = copyOnDeath;
    }

    public static <T> Builder<T> builder(ResourceLocation id, Supplier<T> factory) {
        return new Builder<>(id, factory);
    }

    @Nullable
    public static MouseAnchorType<?> get(ResourceLocation id) {
        return REGISTRY.get(id);
    }

    public static Collection<MouseAnchorType<?>> all() {
        return Collections.unmodifiableCollection(REGISTRY.values());
    }

    public ResourceLocation getId()                { return id; }
    public NbtBox getNbtScope()                    { return nbtScope; }
    public T createDefault()                       { return factory.get(); }
    public boolean isPersistent()                  { return persistent; }
    public boolean isCopyOnDeath()                 { return copyOnDeath; }

    public void read(T instance, CompoundTag tag)  { if (reader != null) reader.accept(instance, tag); }
    public void write(T instance, CompoundTag tag) { if (writer != null) writer.accept(instance, tag); }

    public static final class Builder<T> {
        private final ResourceLocation           id;
        private final Supplier<T>                factory;
        private       NbtBox                     nbtScope;
        private       BiConsumer<T, CompoundTag> reader;
        private       BiConsumer<T, CompoundTag> writer;
        private       boolean                    persistent  = true;
        private       boolean                    copyOnDeath = false;

        private Builder(ResourceLocation id, Supplier<T> factory) {
            this.id = Objects.requireNonNull(id, "Attachment id cannot be null");
            this.factory = Objects.requireNonNull(factory, "Attachment factory cannot be null");
            nbtScope = MouseNbt.forMod(id.getNamespace()).container("attachments", id.getPath());
        }

        public Builder<T> nbtScope(NbtBox scope) {
            nbtScope = Objects.requireNonNull(scope);
            return this;
        }

        public Builder<T> serializer(BiConsumer<T, CompoundTag> reader, BiConsumer<T, CompoundTag> writer) {
            this.reader = reader;
            this.writer = writer;
            return this;
        }

        public Builder<T> nonPersistent() {
            persistent = false;
            return this;
        }

        public Builder<T> copyOnDeath() {
            copyOnDeath = true;
            return this;
        }

        public MouseAnchorType<T> build() {
            if (reader == null || writer == null) {
                reader = (inst, tag) -> { if (inst instanceof MouseAnchorParser s) s.readFromNbt(tag); };
                writer = (inst, tag) -> { if (inst instanceof MouseAnchorParser s) s.writeToNbt(tag); };
            }
            MouseAnchorType<T> type = new MouseAnchorType<>(id, nbtScope, factory, reader, writer, persistent, copyOnDeath);
            if (REGISTRY.putIfAbsent(id, type) != null) {
                throw new IllegalStateException("Duplicate MouseAnchorType id: " + id);
            }
            return type;
        }
    }
}