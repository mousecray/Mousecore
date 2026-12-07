/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.minecraft.nbt;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Type-safe descriptor for reading and writing values in a {@link CompoundTag}.
 *
 * @param <T> the Java value type stored under this key
 */
public final class NbtKey<T> {
    private final String      name;
    private final Reader<T>   reader;
    private final Writer<T>   writer;
    private final Supplier<T> defaultSupplier;

    @FunctionalInterface
    public interface Reader<T> {
        @Nullable T read(CompoundTag tag, String key);
    }

    @FunctionalInterface
    public interface Writer<T> {
        void write(CompoundTag tag, String key, T value);
    }

    private NbtKey(String name, Reader<T> reader, Writer<T> writer, Supplier<T> defaultSupplier) {
        this.name = Objects.requireNonNull(name);
        this.reader = Objects.requireNonNull(reader);
        this.writer = Objects.requireNonNull(writer);
        this.defaultSupplier = Objects.requireNonNull(defaultSupplier);
    }

    public String name()                { return name; }
    public T defaultValue()             { return defaultSupplier.get(); }
    public boolean has(CompoundTag tag) { return reader.read(tag, name) != null; }

    public T get(CompoundTag tag) {
        T val = reader.read(tag, name);
        return val != null ? val : defaultSupplier.get();
    }

    public void set(CompoundTag tag, @Nullable T value) {
        if (value == null) {
            tag.remove(name);
        } else {
            writer.write(tag, name, value);
        }
    }

    // --- Primitives ---

    public static NbtKey<Integer> ofInt(String key, int def) {
        return new NbtKey<>(key,
                (t, k) -> t.contains(k, Tag.TAG_ANY_NUMERIC) ? t.getInt(k) : null,
                CompoundTag::putInt, () -> def);
    }

    public static NbtKey<Long> ofLong(String key, long def) {
        return new NbtKey<>(key,
                (t, k) -> t.contains(k, Tag.TAG_ANY_NUMERIC) ? t.getLong(k) : null,
                CompoundTag::putLong, () -> def);
    }

    public static NbtKey<Float> ofFloat(String key, float def) {
        return new NbtKey<>(key,
                (t, k) -> t.contains(k, Tag.TAG_ANY_NUMERIC) ? t.getFloat(k) : null,
                CompoundTag::putFloat, () -> def);
    }

    public static NbtKey<Double> ofDouble(String key, double def) {
        return new NbtKey<>(key,
                (t, k) -> t.contains(k, Tag.TAG_ANY_NUMERIC) ? t.getDouble(k) : null,
                CompoundTag::putDouble, () -> def);
    }

    public static NbtKey<Boolean> ofBoolean(String key, boolean def) {
        return new NbtKey<>(key,
                (t, k) -> t.contains(k, Tag.TAG_BYTE) ? t.getBoolean(k) : null,
                CompoundTag::putBoolean, () -> def);
    }

    public static NbtKey<Byte> ofByte(String key, byte def) {
        return new NbtKey<>(key,
                (t, k) -> t.contains(k, Tag.TAG_ANY_NUMERIC) ? t.getByte(k) : null,
                CompoundTag::putByte, () -> def);
    }

    public static NbtKey<Short> ofShort(String key, short def) {
        return new NbtKey<>(key,
                (t, k) -> t.contains(k, Tag.TAG_ANY_NUMERIC) ? t.getShort(k) : null,
                CompoundTag::putShort, () -> def);
    }

    public static NbtKey<String> ofString(String key, String def) {
        return new NbtKey<>(key,
                (t, k) -> t.contains(k, Tag.TAG_STRING) ? t.getString(k) : null,
                CompoundTag::putString, () -> def);
    }

    // --- Arrays & Minecraft types ---

    public static NbtKey<UUID> ofUuid(String key) {
        return new NbtKey<>(key,
                (t, k) -> t.hasUUID(k) ? t.getUUID(k) : null,
                CompoundTag::putUUID, () -> null);
    }

    public static NbtKey<byte[]> ofByteArray(String key) {
        return new NbtKey<>(key,
                (t, k) -> t.contains(k, Tag.TAG_BYTE_ARRAY) ? t.getByteArray(k) : null,
                CompoundTag::putByteArray, () -> new byte[0]);
    }

    public static NbtKey<int[]> ofIntArray(String key) {
        return new NbtKey<>(key,
                (t, k) -> t.contains(k, Tag.TAG_INT_ARRAY) ? t.getIntArray(k) : null,
                CompoundTag::putIntArray, () -> new int[0]);
    }

    public static NbtKey<long[]> ofLongArray(String key) {
        return new NbtKey<>(key,
                (t, k) -> t.contains(k, Tag.TAG_LONG_ARRAY) ? t.getLongArray(k) : null,
                CompoundTag::putLongArray, () -> new long[0]);
    }

    public static NbtKey<CompoundTag> ofCompound(String key) {
        return new NbtKey<>(key,
                (t, k) -> t.contains(k, Tag.TAG_COMPOUND) ? t.getCompound(k) : null,
                CompoundTag::put, CompoundTag::new);
    }

    public static NbtKey<BlockPos> ofBlockPos(String key) {
        return new NbtKey<>(key,
                (t, k) -> t.contains(k, Tag.TAG_COMPOUND) ? NbtUtils.readBlockPos(t.getCompound(k)) : null,
                (t, k, pos) -> t.put(k, NbtUtils.writeBlockPos(pos)),
                () -> null);
    }

    public static NbtKey<ResourceLocation> ofResourceLocation(String key, @Nullable ResourceLocation def) {
        return new NbtKey<>(key,
                (t, k) -> t.contains(k, Tag.TAG_STRING) ? ResourceLocation.tryParse(t.getString(k)) : null,
                (t, k, rl) -> t.putString(k, rl.toString()),
                () -> def);
    }

    public static NbtKey<ItemStack> ofItemStack(String key) {
        return new NbtKey<>(key,
                (t, k) -> t.contains(k, Tag.TAG_COMPOUND) ? ItemStack.of(t.getCompound(k)) : null,
                (t, k, stack) -> t.put(k, stack.save(new CompoundTag())),
                () -> ItemStack.EMPTY);
    }

    public static <E extends Enum<E>> NbtKey<E> ofEnum(String key, Class<E> enumClass, E def) {
        return new NbtKey<>(key,
                (t, k) -> {
                    if (!t.contains(k, Tag.TAG_STRING)) return null;
                    try { return Enum.valueOf(enumClass, t.getString(k)); } catch (IllegalArgumentException ignored) { return null; }
                },
                (t, k, val) -> t.putString(k, val.name()),
                () -> def);
    }

    public static <E> NbtKey<List<E>> ofList(String key, int elementTagType,
                                             Function<E, Tag> encoder, Function<Tag, E> decoder) {
        return new NbtKey<>(key,
                (t, k) -> {
                    if (!t.contains(k, Tag.TAG_LIST)) return null;
                    ListTag listTag = t.getList(k, elementTagType);
                    List<E> result  = new ArrayList<>(listTag.size());
                    for (Tag element : listTag) {
                        result.add(decoder.apply(element));
                    }
                    return result;
                },
                (t, k, list) -> {
                    ListTag listTag = new ListTag();
                    for (E item : list) {
                        listTag.add(encoder.apply(item));
                    }
                    t.put(k, listTag);
                },
                ArrayList::new);
    }

    /**
     * Creates a key backed by a Mojang DFU {@link Codec}.
     */
    public static <T> NbtKey<T> ofCodec(String key, Codec<T> codec, Supplier<T> defaultSupplier) {
        return new NbtKey<>(key,
                (t, k) -> {
                    Tag raw = t.get(k);
                    if (raw == null) return null;
                    return codec.parse(NbtOps.INSTANCE, raw).result().orElse(null);
                },
                (t, k, val) -> codec.encodeStart(NbtOps.INSTANCE, val)
                        .result()
                        .ifPresent(encoded -> t.put(k, encoded)),
                defaultSupplier);
    }
}