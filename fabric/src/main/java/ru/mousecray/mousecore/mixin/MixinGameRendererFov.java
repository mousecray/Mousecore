/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.mixin;

import net.minecraft.client.Camera;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.mousecray.mousecore.api.arch.event.MouseEventBus;
import ru.mousecray.mousecore.api.arch.event.client.render.MouseViewportComputeFovEvent;

@Mixin(GameRenderer.class)
public abstract class MixinGameRendererFov {
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void mousecore$onGetFov(Camera camera, float partialTick, boolean useFovSetting, CallbackInfoReturnable<Double> cir) {
        if (!MouseEventBus.hasListeners(MouseViewportComputeFovEvent.class)) return;
        MouseViewportComputeFovEvent event = MouseEventBus.post(new MouseViewportComputeFovEvent(
                camera,
                partialTick,
                cir.getReturnValue()
        ));
        cir.setReturnValue(event.getFov());
    }
}