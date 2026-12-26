/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.mousecray.mousecore.api.arch.event.MouseEventBus;
import ru.mousecray.mousecore.api.arch.event.client.input.MouseButtonInputEvent;
import ru.mousecray.mousecore.api.arch.event.client.input.MouseScrollInputEvent;

@Mixin(MouseHandler.class)
public abstract class MixinMouseHandler {
    @Shadow @Final private Minecraft minecraft;

    @Shadow public abstract boolean isLeftPressed();
    @Shadow public abstract boolean isMiddlePressed();
    @Shadow public abstract boolean isRightPressed();
    @Shadow public abstract double xpos();
    @Shadow public abstract double ypos();

    @Inject(method = "onPress", at = @At("HEAD"), cancellable = true)
    private void mousecore$onMousePressPre(long windowPointer, int button, int action, int modifiers, CallbackInfo ci) {
        if (windowPointer != minecraft.getWindow().getWindow() || !MouseEventBus.hasListeners(MouseButtonInputEvent.class)) return;
        if (MouseEventBus.post(new MouseButtonInputEvent(MouseButtonInputEvent.Phase.PRE, button, action, modifiers)).isCanceled()) {
            ci.cancel();
        }
    }

    @Inject(method = "onPress", at = @At("RETURN"))
    private void mousecore$onMousePressPost(long windowPointer, int button, int action, int modifiers, CallbackInfo ci) {
        if (windowPointer == minecraft.getWindow().getWindow() && MouseEventBus.hasListeners(MouseButtonInputEvent.class)) {
            MouseEventBus.post(new MouseButtonInputEvent(MouseButtonInputEvent.Phase.POST, button, action, modifiers));
        }
    }

    @Inject(method = "onScroll", at = @At("HEAD"), cancellable = true)
    private void mousecore$onScroll(long windowPointer, double xOffset, double yOffset, CallbackInfo ci) {
        if (windowPointer != minecraft.getWindow().getWindow() || !MouseEventBus.hasListeners(MouseScrollInputEvent.class)) return;
        double delta  = (minecraft.options.discreteMouseScroll().get() ? Math.signum(yOffset) : yOffset) * minecraft.options.mouseWheelSensitivity().get();
        var    window = minecraft.getWindow();
        double mouseX = xpos() * window.getGuiScaledWidth() / window.getScreenWidth();
        double mouseY = ypos() * window.getGuiScaledHeight() / window.getScreenHeight();
        if (MouseEventBus.post(new MouseScrollInputEvent(delta, isLeftPressed(), isMiddlePressed(), isRightPressed(), mouseX, mouseY)).isCanceled()) {
            ci.cancel();
        }
    }
}