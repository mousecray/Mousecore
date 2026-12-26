/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.mixin;

import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.mousecray.mousecore.api.arch.event.MouseEventBus;
import ru.mousecray.mousecore.api.arch.event.client.render.MouseViewportComputeCameraAnglesEvent;

@Mixin(Camera.class)
public abstract class MixinCameraAngles {
    @Shadow private float yRot;
    @Shadow private float xRot;

    @Shadow protected abstract void setRotation(float yRot, float xRot);

    @Inject(method = "setup", at = @At("RETURN"))
    private void mousecore$onSetupCamera(
            BlockGetter level,
            Entity entity,
            boolean detached,
            boolean thirdPersonReverse,
            float partialTick,
            CallbackInfo ci
    ) {
        if (!MouseEventBus.hasListeners(MouseViewportComputeCameraAnglesEvent.class)) return;
        MouseViewportComputeCameraAnglesEvent event = MouseEventBus.post(
                new MouseViewportComputeCameraAnglesEvent((Camera) (Object) this, partialTick, yRot, xRot, 0.0F)
        );
        if (event.getYaw() != yRot || event.getPitch() != xRot) {
            setRotation(event.getYaw(), event.getPitch());
        }
    }
}