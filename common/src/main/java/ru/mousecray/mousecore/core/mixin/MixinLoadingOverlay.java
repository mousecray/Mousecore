/*******************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 ******************************************************************************/

package ru.mousecray.mousecore.core.mixin;

import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.LoadingOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.mousecray.mousecore.api.utils.MouseMath;
import ru.mousecray.mousecore.core.arch.load.LoadingBarRenderer;
import ru.mousecray.mousecore.core.arch.load.LoadingFont;
import ru.mousecray.mousecore.core.arch.load.MouseLoadProgress;

@Mixin(LoadingOverlay.class)
public abstract class MixinLoadingOverlay {
    @Shadow private long fadeOutStart;

    @Inject(method = "render", at = @At("TAIL"))
    private void mousecore$renderBars(GuiGraphics g, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        float f = fadeOutStart > -1L ? (float) (Util.getMillis() - fadeOutStart) / 1000.0F : -1.0F;

        if (f >= 1.0F) {
            LoadingFont.dispose();
            return;
        }

        float alpha = f >= 0.0F ? 1.0F - MouseMath.clamp(f, 0.0F, 1.0F) : 1.0F;

        int x = (g.guiWidth() - LoadingBarRenderer.BAR_WIDTH) / 2;
        int y = MouseMath.round(g.guiHeight() * 0.12f);

        LoadingBarRenderer.draw(g, x, y, MouseLoadProgress.getDisplayMod(), MouseLoadProgress.getDisplayProgress(), alpha);
    }
}