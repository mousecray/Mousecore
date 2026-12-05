/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.platform;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;
import ru.mousecray.mousecore.api.platform.NbtPlatformBridge;
import ru.mousecray.mousecore.nbt.PersistentDataHolder;

public class FabricNbtPlatformBridge extends NbtPlatformBridge {
    @Override @Nullable
    public CompoundTag getPersistentDataOrNull(Entity entity) { return ((PersistentDataHolder) entity).mousecore$getPersistentDataOrNull(); }

    @Override
    public CompoundTag getOrCreatePersistentData(Entity entity) { return ((PersistentDataHolder) entity).mousecore$getOrCreatePersistentData(); }

    @Override
    public void clearPersistentDataIfEmpty(Entity entity) { ((PersistentDataHolder) entity).mousecore$clearPersistentDataIfEmpty(); }

    @Override @Nullable
    public CompoundTag getPersistentDataOrNull(BlockEntity blockEntity) { return ((PersistentDataHolder) blockEntity).mousecore$getPersistentDataOrNull(); }

    @Override
    public CompoundTag getOrCreatePersistentData(BlockEntity blockEntity) { return ((PersistentDataHolder) blockEntity).mousecore$getOrCreatePersistentData(); }

    @Override
    public void clearPersistentDataIfEmpty(BlockEntity blockEntity) { ((PersistentDataHolder) blockEntity).mousecore$clearPersistentDataIfEmpty(); }
}