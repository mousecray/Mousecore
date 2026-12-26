/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.mixin;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.mousecray.mousecore.api.arch.event.MouseEventBus;
import ru.mousecray.mousecore.api.arch.event.client.screen.MouseContainerScreenRenderBgEvent;
import ru.mousecray.mousecore.api.arch.event.client.screen.MouseContainerScreenRenderFgEvent;

@Mixin(AbstractContainerScreen.class)
public abstract class MixinContainerScreenRender {
    @Unique private int mousecore$lastMouseX;
    @Unique private int mousecore$lastMouseY;

    @Inject(method = "render", at = @At("HEAD"))
    private void mousecore$captureMouse(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        mousecore$lastMouseX = mouseX;
        mousecore$lastMouseY = mouseY;
    }

    @Inject(
            method = "render",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;renderBg(Lnet/minecraft/client/gui/GuiGraphics;FII)V",
                    shift = At.Shift.AFTER
            )
    )
    private void mousecore$onRenderBg(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        if (MouseEventBus.hasListeners(MouseContainerScreenRenderBgEvent.class)) {
            MouseEventBus.post(new MouseContainerScreenRenderBgEvent((AbstractContainerScreen<?>) (Object) this, guiGraphics, mouseX, mouseY));
        }
    }

    @Inject(method = "renderLabels", at = @At("RETURN"))
    private void mousecore$onRenderFg(GuiGraphics guiGraphics, int mouseX, int mouseY, CallbackInfo ci) {
        if (MouseEventBus.hasListeners(MouseContainerScreenRenderFgEvent.class)) {
            MouseEventBus.post(new MouseContainerScreenRenderFgEvent(
                    (AbstractContainerScreen<?>) (Object) this,
                    guiGraphics,
                    mousecore$lastMouseX,
                    mousecore$lastMouseY
            ));
        }
    }
}