/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.mixin;

import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.mousecray.mousecore.api.arch.event.MouseEventBus;
import ru.mousecray.mousecore.api.arch.event.entity.MouseEntityMountEvent;

@Mixin(Entity.class)
public abstract class MixinEntityMount {
    @Inject(method = "startRiding(Lnet/minecraft/world/entity/Entity;Z)Z", at = @At("HEAD"), cancellable = true)
    private void mousecore$onStartRiding(Entity vehicle, boolean force, CallbackInfoReturnable<Boolean> cir) {
        if (!MouseEventBus.hasListeners(MouseEntityMountEvent.class)) return;
        Entity self = (Entity) (Object) this;
        if (MouseEventBus.post(new MouseEntityMountEvent(self, vehicle, self.level(), true)).isCanceled()) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "removeVehicle", at = @At("HEAD"), cancellable = true)
    private void mousecore$onRemoveVehicle(CallbackInfo ci) {
        Entity self    = (Entity) (Object) this;
        Entity vehicle = self.getVehicle();
        if (vehicle == null || !MouseEventBus.hasListeners(MouseEntityMountEvent.class)) return;
        if (MouseEventBus.post(new MouseEntityMountEvent(self, vehicle, self.level(), false)).isCanceled()) {
            ci.cancel();
        }
    }
}