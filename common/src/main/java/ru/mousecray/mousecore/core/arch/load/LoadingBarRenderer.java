/*******************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 ******************************************************************************/

package ru.mousecray.mousecore.core.arch.load;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.util.FastColor;
import org.joml.Matrix4f;
import ru.mousecray.mousecore.api.utils.MouseMath;

import javax.annotation.Nullable;

public final class LoadingBarRenderer {
    public static final  int   BAR_WIDTH  = 80;
    public static final  int   BAR_HEIGHT = 6;
    private static final int   PADDING    = 1;
    private static final float TEXT_SCALE = 1.0F;
    private static final float TEXT_GAP   = 4.0F;

    private LoadingBarRenderer() { }

    public static void draw(GuiGraphics g, int x, int y, @Nullable String currentMod, float progress, float alpha) {
        if (GameRenderer.getPositionColorShader() == null || GameRenderer.getPositionTexColorShader() == null) return;

        int a = MouseMath.round(MouseMath.clamp1f(alpha) * 255.0F);
        if (a < 4) return;

        int textColor = FastColor.ARGB32.color(a, 255, 255, 255);
        int bgColor   = FastColor.ARGB32.color(MouseMath.round(a * 0.55f), 0, 0, 0);
        int fgColor   = FastColor.ARGB32.color(a, 74, 144, 217);

        g.pose().pushPose();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();

        Matrix4f matrix = g.pose().last().pose();

        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);

        BufferBuilder bb = Tesselator.getInstance().getBuilder();
        bb.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);

        addRect(bb, matrix, x, y, x + BAR_WIDTH, y + BAR_HEIGHT, bgColor);

        int   innerWidth      = BAR_WIDTH - PADDING * 2;
        float clampedProgress = MouseMath.clamp1f(progress);
        if (clampedProgress > 0.0F) {
            int fillWidth = MouseMath.round(innerWidth * clampedProgress);
            if (fillWidth > 0) {
                addRect(bb, matrix, x + PADDING, y + PADDING, x + PADDING + fillWidth, y + BAR_HEIGHT - PADDING, fgColor);
            }
        } else {
            long  time    = System.currentTimeMillis();
            float phase   = (time % 2000L) / 2000f;
            int   segment = MouseMath.min(25, innerWidth / 2);
            int   offset  = (int) ((innerWidth - segment) * MouseMath.abs(1.0f - 2.0f * phase));
            int   segX    = x + PADDING + offset;
            addRect(bb, matrix, segX, y + PADDING, segX + segment, y + BAR_HEIGHT - PADDING, fgColor);
        }

        BufferUploader.drawWithShader(bb.end());

        String prefix      = "Mousecore:";
        float  prefixWidth = LoadingFont.width(prefix) * TEXT_SCALE;
        LoadingFont.draw(g, prefix, x - TEXT_GAP - prefixWidth, y, TEXT_SCALE, textColor);

        if (currentMod != null && !currentMod.isEmpty()) {
            LoadingFont.draw(g, currentMod, x + BAR_WIDTH + TEXT_GAP, y, TEXT_SCALE, textColor);
        }

        RenderSystem.enableDepthTest();
        g.pose().popPose();
    }

    private static void addRect(BufferBuilder bb, Matrix4f m, float x0, float y0, float x1, float y1, int argb) {
        float a = ((argb >> 24) & 0xFF) / 255.0F;
        float r = ((argb >> 16) & 0xFF) / 255.0F;
        float g = ((argb >> 8) & 0xFF) / 255.0F;
        float b = (argb & 0xFF) / 255.0F;

        bb.vertex(m, x0, y1, 0.0F).color(r, g, b, a).endVertex();
        bb.vertex(m, x1, y1, 0.0F).color(r, g, b, a).endVertex();
        bb.vertex(m, x1, y0, 0.0F).color(r, g, b, a).endVertex();
        bb.vertex(m, x0, y0, 0.0F).color(r, g, b, a).endVertex();
    }
}