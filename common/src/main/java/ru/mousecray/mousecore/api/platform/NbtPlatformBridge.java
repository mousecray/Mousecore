/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.platform;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;

import java.util.ServiceLoader;

/**
 * Platform abstraction bridge providing access to persistent NBT storage
 * on {@link Entity} (including {@link net.minecraft.world.entity.player.Player}) and {@link BlockEntity}.
 */
public abstract class NbtPlatformBridge {
    @Nullable
    private static final NbtPlatformBridge INSTANCE = ServiceLoader
            .load(NbtPlatformBridge.class, NbtPlatformBridge.class.getClassLoader())
            .findFirst()
            .orElse(null);

    protected NbtPlatformBridge() { }

    public static NbtPlatformBridge getInstance() {
        if (INSTANCE == null) {
            throw new IllegalStateException(
                    """
                            ===============================================================
                            [Mousecore API] Critical error: NbtPlatformBridge implementation is missing!
                            Neither 'mousecore-fabric' nor 'mousecore-forge' platform service was loaded.
                            Please verify your mod installation, META-INF/services registration, or contact the author.
                            ==============================================================="""
            );
        }
        return INSTANCE;
    }

    /**
     * Returns the persistent {@link CompoundTag} of an entity without allocating it if absent.
     * For {@link net.minecraft.world.entity.player.Player}, this tag persists across death and dimension changes.
     */
    @Nullable
    public abstract CompoundTag getPersistentDataOrNull(Entity entity);

    /**
     * Returns or creates the persistent {@link CompoundTag} of an entity.
     */
    public abstract CompoundTag getOrCreatePersistentData(Entity entity);

    /**
     * Removes or clears the persistent {@link CompoundTag} of an entity if it is empty.
     */
    public abstract void clearPersistentDataIfEmpty(Entity entity);

    /**
     * Returns the persistent {@link CompoundTag} of a block entity without allocating it if absent.
     */
    @Nullable
    public abstract CompoundTag getPersistentDataOrNull(BlockEntity blockEntity);

    /**
     * Returns or creates the persistent {@link CompoundTag} of a block entity.
     */
    public abstract CompoundTag getOrCreatePersistentData(BlockEntity blockEntity);

    /**
     * Removes or clears the persistent {@link CompoundTag} of a block entity if it is empty.
     */
    public abstract void clearPersistentDataIfEmpty(BlockEntity blockEntity);
}