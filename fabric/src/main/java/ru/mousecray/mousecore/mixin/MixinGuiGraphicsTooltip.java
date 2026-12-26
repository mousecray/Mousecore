/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.mixin;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.mousecray.mousecore.api.arch.event.MouseEventBus;
import ru.mousecray.mousecore.api.arch.event.client.render.MouseRenderTooltipEvent;

@Mixin(GuiGraphics.class)
public abstract class MixinGuiGraphicsTooltip {
    @Unique private boolean mousecore$inModifiedTooltip;

    @Inject(
            method = "renderTooltip(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;II)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private void mousecore$onRenderTooltip(Font font, ItemStack stack, int mouseX, int mouseY, CallbackInfo ci) {
        if (mousecore$inModifiedTooltip || !MouseEventBus.hasListeners(MouseRenderTooltipEvent.class)) return;
        GuiGraphics             self  = (GuiGraphics) (Object) this;
        MouseRenderTooltipEvent event = MouseEventBus.post(new MouseRenderTooltipEvent(stack, self, mouseX, mouseY, font));
        if (event.isCanceled()) ci.cancel();
        else if (event.getX() != mouseX || event.getY() != mouseY) {
            mousecore$inModifiedTooltip = true;
            try {
                self.renderTooltip(font, stack, event.getX(), event.getY());
            } finally {
                mousecore$inModifiedTooltip = false;
            }
            ci.cancel();
        }
    }
}