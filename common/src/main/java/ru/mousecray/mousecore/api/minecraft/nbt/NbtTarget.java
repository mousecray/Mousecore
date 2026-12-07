/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.minecraft.nbt;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;
import ru.mousecray.mousecore.api.platform.NbtPlatformBridge;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Adapter defining how a root {@link CompoundTag} is accessed, cleared, and marked dirty for a target type {@code T}.
 *
 * @param <T> the target object type
 */
public interface NbtTarget<T> {
    /**
     * Checks whether the target instance can currently hold NBT data safely.
     */
    boolean isValid(T target);

    /**
     * Returns the existing root {@link CompoundTag} without creating one, or {@code null} if absent.
     */
    @Nullable
    CompoundTag getTag(T target);

    /**
     * Returns the root {@link CompoundTag}, creating and attaching it if necessary.
     */
    CompoundTag getOrCreateTag(T target);

    /**
     * Removes or detaches the root {@link CompoundTag} from the target if it is empty.
     */
    void clearTagIfEmpty(T target);

    /**
     * Notifies the target that its NBT data has changed (e.g., {@link BlockEntity#setChanged()}).
     */
    default void markDirty(T target) { }

    NbtTarget<CompoundTag> COMPOUND = new NbtTarget<>() {
        @Override public boolean isValid(CompoundTag target)            { return target != null; }
        @Override public CompoundTag getTag(CompoundTag target)         { return target; }
        @Override public CompoundTag getOrCreateTag(CompoundTag target) { return target; }
        @Override public void clearTagIfEmpty(CompoundTag target)       { }
    };

    NbtTarget<ItemStack> ITEM_STACK = new NbtTarget<>() {
        @Override
        public boolean isValid(ItemStack stack) {
            return stack != null && !stack.isEmpty();
        }

        @Override
        @Nullable
        public CompoundTag getTag(ItemStack stack) {
            return isValid(stack) && stack.hasTag() ? stack.getTag() : null;
        }

        @Override
        public CompoundTag getOrCreateTag(ItemStack stack) {
            return isValid(stack) ? stack.getOrCreateTag() : new CompoundTag();
        }

        @Override
        public void clearTagIfEmpty(ItemStack stack) {
            if (isValid(stack) && stack.hasTag()) {
                CompoundTag tag = stack.getTag();
                if (tag != null && tag.isEmpty()) {
                    stack.setTag(null);
                }
            }
        }
    };

    NbtTarget<Entity> ENTITY = new NbtTarget<>() {
        @Override public boolean isValid(Entity entity) { return entity != null; }

        @Override
        @Nullable
        public CompoundTag getTag(Entity entity) {
            return entity != null ? NbtPlatformBridge.getInstance().getPersistentDataOrNull(entity) : null;
        }

        @Override
        public CompoundTag getOrCreateTag(Entity entity) {
            return entity != null ? NbtPlatformBridge.getInstance().getOrCreatePersistentData(entity) : new CompoundTag();
        }

        @Override
        public void clearTagIfEmpty(Entity entity) {
            if (entity != null) NbtPlatformBridge.getInstance().clearPersistentDataIfEmpty(entity);
        }
    };

    /**
     * Dedicated target for {@link Player} instances. Persistence across death and dimension travel
     * is handled automatically by the platform implementation.
     */
    NbtTarget<Player> PLAYER = new NbtTarget<>() {
        @Override public boolean isValid(Player player) { return player != null; }

        @Override
        @Nullable
        public CompoundTag getTag(Player player) {
            return player != null ? NbtPlatformBridge.getInstance().getPersistentDataOrNull(player) : null;
        }

        @Override
        public CompoundTag getOrCreateTag(Player player) {
            return player != null ? NbtPlatformBridge.getInstance().getOrCreatePersistentData(player) : new CompoundTag();
        }

        @Override
        public void clearTagIfEmpty(Player player) {
            if (player != null) NbtPlatformBridge.getInstance().clearPersistentDataIfEmpty(player);
        }
    };

    NbtTarget<BlockEntity> BLOCK_ENTITY = new NbtTarget<>() {
        @Override public boolean isValid(BlockEntity be) { return be != null && !be.isRemoved(); }

        @Override
        @Nullable
        public CompoundTag getTag(BlockEntity be) {
            return be != null ? NbtPlatformBridge.getInstance().getPersistentDataOrNull(be) : null;
        }

        @Override
        public CompoundTag getOrCreateTag(BlockEntity be) {
            return be != null ? NbtPlatformBridge.getInstance().getOrCreatePersistentData(be) : new CompoundTag();
        }

        @Override
        public void clearTagIfEmpty(BlockEntity be) {
            if (be != null) NbtPlatformBridge.getInstance().clearPersistentDataIfEmpty(be);
        }

        @Override
        public void markDirty(BlockEntity be) {
            if (be != null && !be.isRemoved()) {
                be.setChanged();
            }
        }
    };

    /**
     * Global registry for resolving {@link NbtTarget} adapters for custom types.
     */
    final class Registry {
        private static final Map<Class<?>, NbtTarget<?>> TARGETS = new ConcurrentHashMap<>();

        static {
            register(CompoundTag.class, COMPOUND);
            register(ItemStack.class, ITEM_STACK);
            register(Player.class, PLAYER);
            register(Entity.class, ENTITY);
            register(BlockEntity.class, BLOCK_ENTITY);
        }

        public static <T> void register(Class<T> type, NbtTarget<? super T> target) {
            TARGETS.put(type, target);
        }

        @SuppressWarnings("unchecked")
        public static <T> NbtTarget<T> resolve(T instance) {
            if (instance instanceof ItemStack) return (NbtTarget<T>) ITEM_STACK;
            if (instance instanceof Player) return (NbtTarget<T>) PLAYER;
            if (instance instanceof Entity) return (NbtTarget<T>) ENTITY;
            if (instance instanceof BlockEntity) return (NbtTarget<T>) BLOCK_ENTITY;
            if (instance instanceof CompoundTag) return (NbtTarget<T>) COMPOUND;

            Class<?>     cls    = instance.getClass();
            NbtTarget<?> direct = TARGETS.get(cls);
            if (direct != null) return (NbtTarget<T>) direct;

            for (Map.Entry<Class<?>, NbtTarget<?>> entry : TARGETS.entrySet()) {
                if (entry.getKey().isInstance(instance)) {
                    return (NbtTarget<T>) entry.getValue();
                }
            }
            throw new IllegalArgumentException("No NbtTarget registered for " + cls.getName());
        }
    }
}