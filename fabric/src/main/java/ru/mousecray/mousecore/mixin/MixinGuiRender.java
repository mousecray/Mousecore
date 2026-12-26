/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.mixin;

import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.mousecray.mousecore.api.arch.event.MouseEventBus;
import ru.mousecray.mousecore.api.arch.event.client.input.MouseButtonInputEvent;
import ru.mousecray.mousecore.api.arch.event.client.render.MouseRenderGuiEvent;

@Mixin(Gui.class)
public abstract class MixinGuiRender {
    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void mousecore$onRenderPre(GuiGraphics guiGraphics, float partialTick, CallbackInfo ci) {
        if (!MouseEventBus.hasListeners(MouseRenderGuiEvent.class)) return;
        if (MouseEventBus.post(new MouseRenderGuiEvent(MouseButtonInputEvent.Phase.PRE, guiGraphics, partialTick)).isCanceled()) {
            ci.cancel();
        }
    }

    @Inject(method = "render", at = @At("RETURN"))
    private void mousecore$onRenderPost(GuiGraphics guiGraphics, float partialTick, CallbackInfo ci) {
        if (MouseEventBus.hasListeners(MouseRenderGuiEvent.class)) {
            MouseEventBus.post(new MouseRenderGuiEvent(MouseButtonInputEvent.Phase.POST, guiGraphics, partialTick));
        }
    }
}