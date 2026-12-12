package ru.mousecray.mousecore.platform;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;
import ru.mousecray.mousecore.api.platform.NbtPlatformBridge;
import ru.mousecray.mousecore.mixin.BlockEntityAccessor;

public class ForgeNbtPlatformBridge extends NbtPlatformBridge {

    @Override
    @Nullable
    public CompoundTag getPersistentDataOrNull(Entity entity) {
        CompoundTag root = entity.getPersistentData();
        if (entity instanceof Player) {
            if (!root.contains(Player.PERSISTED_NBT_TAG, Tag.TAG_COMPOUND)) return null;
            CompoundTag persisted = root.getCompound(Player.PERSISTED_NBT_TAG);
            return persisted.isEmpty() ? null : persisted;
        }
        return root.isEmpty() ? null : root;
    }

    @Override
    public CompoundTag getOrCreatePersistentData(Entity entity) {
        CompoundTag root = entity.getPersistentData();
        if (entity instanceof Player) {
            if (!root.contains(Player.PERSISTED_NBT_TAG, Tag.TAG_COMPOUND)) {
                CompoundTag persisted = new CompoundTag();
                root.put(Player.PERSISTED_NBT_TAG, persisted);
                return persisted;
            }
            return root.getCompound(Player.PERSISTED_NBT_TAG);
        }
        return root;
    }

    @Override
    public void clearPersistentDataIfEmpty(Entity entity) {
        if (entity instanceof Player) {
            CompoundTag root = entity.getPersistentData();
            if (root.contains(Player.PERSISTED_NBT_TAG, Tag.TAG_COMPOUND)
                    && root.getCompound(Player.PERSISTED_NBT_TAG).isEmpty()) {
                root.remove(Player.PERSISTED_NBT_TAG);
            }
        }
    }

    @Override
    @Nullable
    public CompoundTag getPersistentDataOrNull(BlockEntity blockEntity) {
        CompoundTag data = ((BlockEntityAccessor) blockEntity).mousecore$getCustomPersistentData();
        return (data == null || data.isEmpty()) ? null : data;
    }

    @Override
    public CompoundTag getOrCreatePersistentData(BlockEntity blockEntity) {
        return blockEntity.getPersistentData();
    }

    @Override
    public void clearPersistentDataIfEmpty(BlockEntity blockEntity) {
        BlockEntityAccessor accessor = (BlockEntityAccessor) blockEntity;
        CompoundTag         data     = accessor.mousecore$getCustomPersistentData();
        if (data != null && data.isEmpty()) accessor.mousecore$setCustomPersistentData(null);
    }
}