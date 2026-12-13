/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.core.mixin;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.mousecray.mousecore.api.minecraft.achor.MouseAnchorHolder;
import ru.mousecray.mousecore.api.minecraft.achor.MouseAnchorType;
import ru.mousecray.mousecore.api.minecraft.achor.MouseAnchors;

import javax.annotation.Nullable;
import java.util.IdentityHashMap;
import java.util.Map;

@Mixin(Entity.class)
public abstract class MixinEntityAnchor implements MouseAnchorHolder {
    @Unique @Nullable private Map<MouseAnchorType<?>, Object> mousecore$anchors;

    @Override @Nullable public Map<MouseAnchorType<?>, Object> mousecore$getAnchorsOrNull() { return mousecore$anchors; }

    @Override
    public Map<MouseAnchorType<?>, Object> mousecore$getOrCreateAnchors() {
        if (mousecore$anchors == null) mousecore$anchors = new IdentityHashMap<>();
        return mousecore$anchors;
    }

    @Override public void mousecore$clearAnchorsCache() { if (mousecore$anchors != null) mousecore$anchors.clear(); }

    @Inject(method = "saveWithoutId", at = @At("HEAD"))
    private void mousecore$flushAnchors(CompoundTag tag, CallbackInfoReturnable<CompoundTag> cir) {
        if (mousecore$anchors != null && !mousecore$anchors.isEmpty()) MouseAnchors.flush((Entity) (Object) this);
    }

    @Inject(method = "load", at = @At("TAIL"))
    private void mousecore$invalidateAnchors(CompoundTag tag, CallbackInfo ci) { mousecore$clearAnchorsCache(); }
}