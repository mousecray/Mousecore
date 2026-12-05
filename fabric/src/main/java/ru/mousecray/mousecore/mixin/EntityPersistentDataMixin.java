/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.mixin;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.mousecray.mousecore.nbt.PersistentDataHolder;

@Mixin(Entity.class)
public abstract class EntityPersistentDataMixin implements PersistentDataHolder {
    @Unique @Nullable
    private CompoundTag mousecore$persistentData;

    @Override
    @Nullable
    public CompoundTag mousecore$getPersistentDataOrNull() {
        return mousecore$persistentData;
    }

    @Override
    public CompoundTag mousecore$getOrCreatePersistentData() {
        if (mousecore$persistentData == null) mousecore$persistentData = new CompoundTag();
        return mousecore$persistentData;
    }

    @Override
    public void mousecore$clearPersistentDataIfEmpty() {
        if (mousecore$persistentData != null && mousecore$persistentData.isEmpty()) mousecore$persistentData = null;
    }

    @Inject(method = "saveWithoutId", at = @At("RETURN"))
    private void mousecore$savePersistentData(CompoundTag tag, CallbackInfoReturnable<CompoundTag> cir) {
        if (mousecore$persistentData != null && !mousecore$persistentData.isEmpty()) tag.put(PERSISTENT_DATA_KEY, mousecore$persistentData.copy());
    }

    @Inject(method = "load", at = @At("TAIL"))
    private void mousecore$loadPersistentData(CompoundTag tag, CallbackInfo ci) {
        if (tag.contains(PERSISTENT_DATA_KEY, Tag.TAG_COMPOUND)) mousecore$persistentData = tag.getCompound(PERSISTENT_DATA_KEY).copy();
        else mousecore$persistentData = null;
    }
}