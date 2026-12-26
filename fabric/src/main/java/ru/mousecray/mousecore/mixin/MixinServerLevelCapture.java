/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ProgressListener;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.mousecray.mousecore.api.arch.event.MouseEventBus;
import ru.mousecray.mousecore.api.arch.event.level.MouseLevelSaveEvent;
import ru.mousecray.mousecore.event.FabricPlayerEvents;

import javax.annotation.Nullable;

@Mixin(ServerLevel.class)
public abstract class MixinServerLevelCapture {
    @Inject(method = "addFreshEntity", at = @At("HEAD"), cancellable = true)
    private void mousecore$captureEntityDrop(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (entity instanceof ItemEntity itemEntity && FabricPlayerEvents.tryCaptureDrop(itemEntity)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "save", at = @At("RETURN"))
    private void mousecore$onLevelSave(@Nullable ProgressListener progress, boolean flush, boolean skipSave, CallbackInfo ci) {
        if (!skipSave && MouseEventBus.hasListeners(MouseLevelSaveEvent.class)) {
            MouseEventBus.post(new MouseLevelSaveEvent((ServerLevel) (Object) this));
        }
    }
}