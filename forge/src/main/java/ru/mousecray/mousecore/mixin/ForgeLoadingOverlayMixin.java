/*******************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 ******************************************************************************/

package ru.mousecray.mousecore.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexSorting;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraftforge.client.loading.ForgeLoadingOverlay;
import net.minecraftforge.fml.earlydisplay.DisplayWindow;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.mousecray.mousecore.api.utils.MouseStaticData;
import ru.mousecray.mousecore.core.arch.load.LoadingBarRenderer;
import ru.mousecray.mousecore.core.arch.load.LoadingFont;
import ru.mousecray.mousecore.core.arch.load.MouseLoadProgress;
import ru.mousecray.mousecore.core.arch.load.MouseLoadStage;

@Mixin(ForgeLoadingOverlay.class)
public abstract class ForgeLoadingOverlayMixin {
    @Shadow(remap = false) @Final private Minecraft     minecraft;
    @Shadow(remap = false) @Final private DisplayWindow displayWindow;
    @Shadow(remap = false) private        long          fadeOutStart;

    @Unique private final Matrix4f      mousecore$savedProj      = new Matrix4f();
    @Unique private final Matrix4f      mousecore$savedModelView = new Matrix4f();
    @Unique private       VertexSorting mousecore$savedSorting;

    @Inject(method = "render", at = @At("HEAD"))
    private void mousecore$saveGuiState(GuiGraphics graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        mousecore$savedProj.set(RenderSystem.getProjectionMatrix());
        mousecore$savedModelView.set(RenderSystem.getModelViewMatrix());
        mousecore$savedSorting = RenderSystem.getVertexSorting();
    }

    @Inject(method = "render", at = @At("TAIL"))
    private void mousecore$renderForgeBars(GuiGraphics g, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        RenderSystem.setProjectionMatrix(
                mousecore$savedProj,
                mousecore$savedSorting != null ? mousecore$savedSorting : VertexSorting.ORTHOGRAPHIC_Z
        );
        RenderSystem.getModelViewMatrix().set(mousecore$savedModelView);

        float fadeouttimer = fadeOutStart > -1L ? (float) (Util.getMillis() - fadeOutStart) / 1000.0F : -1.0F;

        if (fadeouttimer >= 1.0F) {
            LoadingFont.dispose();
            return;
        }

        float alpha = fadeouttimer >= 0.0F ? 1.0F - Mth.clamp(fadeouttimer, 0.0F, 1.0F) : 1.0F;

        var   window   = minecraft.getWindow();
        int   fbWidth  = window.getWidth();
        int   fbHeight = window.getHeight();
        int   twidth   = displayWindow.context().width();
        int   theight  = displayWindow.context().height();
        float scale    = displayWindow.context().scale() * Math.min((float) fbWidth / twidth, (float) fbHeight / theight) / 2f;

        float wtop    = Mth.clamp(fbHeight * 0.5f - scale * theight, 0, fbHeight);
        float wbottom = Mth.clamp(fbHeight * 0.5f + scale * theight, 0, fbHeight);

        double guiScale        = window.getGuiScale();
        float  canvasTopGui    = (float) ((fbHeight - wbottom) / guiScale);
        float  canvasHeightGui = (float) ((wbottom - wtop) / guiScale);

        int x = (g.guiWidth() - LoadingBarRenderer.BAR_WIDTH) / 2;
        int y = Math.round(canvasTopGui + canvasHeightGui * 0.085f);

        LoadingBarRenderer.drawProgress(g, x, y, MouseStaticData.MOUSECORE_MOD_NAME, MouseLoadProgress.get(MouseLoadStage.CORE), alpha);
        LoadingBarRenderer.drawActivity(g, x, y + 18, MouseStaticData.MOUSECORE_MOD_NAME + " Mods", MouseLoadProgress.getCurrentMod(), alpha);
    }
}