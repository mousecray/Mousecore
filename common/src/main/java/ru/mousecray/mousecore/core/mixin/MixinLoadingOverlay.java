/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.core.mixin;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.LoadingOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.mousecray.mousecore.api.utils.MouseStaticData;
import ru.mousecray.mousecore.core.arch.load.LoadingBarRenderer;
import ru.mousecray.mousecore.core.arch.load.MouseLoadProgress;
import ru.mousecray.mousecore.core.arch.load.MouseLoadStage;

@Mixin(LoadingOverlay.class)
public abstract class MixinLoadingOverlay {
    @Inject(method = "render", at = @At("TAIL"))
    private void mousecore$renderBars(GuiGraphics g, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        int x = 8;
        int y = g.guiHeight() - 60;

        LoadingBarRenderer.drawProgress(g, x, y, MouseStaticData.MOUSECORE_MOD_NAME, MouseLoadProgress.get(MouseLoadStage.CORE));
        LoadingBarRenderer.drawActivity(g, x, y + 32, MouseStaticData.MOUSECORE_MOD_NAME + " Mods", MouseLoadProgress.getCurrentMod());
    }
}