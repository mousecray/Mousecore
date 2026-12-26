/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.mixin;

import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.mousecray.mousecore.api.arch.event.MouseEventBus;
import ru.mousecray.mousecore.api.arch.event.client.input.MouseKeyInputEvent;

@Mixin(KeyboardHandler.class)
public abstract class MixinKeyboardHandler {
    @Shadow @Final private Minecraft minecraft;

    @Inject(method = "keyPress", at = @At("RETURN"))
    private void mousecore$onKeyPress(long windowPointer, int key, int scanCode, int action, int modifiers, CallbackInfo ci) {
        if (windowPointer == minecraft.getWindow().getWindow() && MouseEventBus.hasListeners(MouseKeyInputEvent.class)) {
            MouseEventBus.post(new MouseKeyInputEvent(key, scanCode, action, modifiers));
        }
    }
}