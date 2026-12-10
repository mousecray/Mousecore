/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.core.client.gui.component;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import ru.mousecray.mousecore.api.log.ConsoleColor;
import ru.mousecray.mousecore.api.log.LogPrefixes;
import ru.mousecray.mousecore.core.Mousecore;
import ru.mousecray.mousecore.core.client.gui.MGuiElement;
import ru.mousecray.mousecore.core.client.gui.dim.IGuiShape;
import ru.mousecray.mousecore.core.client.gui.dim.IGuiVector;
import ru.mousecray.mousecore.core.client.gui.dim.MutableGuiShape;
import ru.mousecray.mousecore.core.client.gui.dim.MutableGuiVector;
import ru.mousecray.mousecore.core.client.gui.dim.layout.GuiMargin;
import ru.mousecray.mousecore.core.client.gui.dim.layout.GuiPadding;
import ru.mousecray.mousecore.core.client.gui.dim.layout.GuiScaleRules;
import ru.mousecray.mousecore.core.client.gui.misc.FontSize;

import javax.annotation.Nullable;
import java.nio.IntBuffer;

public class MGuiRenderHelper {
    private static final Vector3f LIGHT0_POS = new Vector3f(0.20000000298023224F, 1.0F, -0.699999988079071F).normalize();
    private static final Vector3f LIGHT1_POS = new Vector3f(-0.20000000298023224F, 1.0F, 0.699999988079071F).normalize();

    public static void drawTexture(GuiGraphics guiGraphics, float x, float y, float u, float v, float uWidth, float vHeight, float width, float height, float tileWidth, float tileHeight) {
        float f  = 1.0F / tileWidth;
        float f1 = 1.0F / tileHeight;
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        Matrix4f      matrix4f      = guiGraphics.pose().last().pose();
        BufferBuilder bufferbuilder = Tesselator.getInstance().getBuilder();
        bufferbuilder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        bufferbuilder.vertex(matrix4f, x, y + height, 0.0F).uv(u * f, (v + vHeight) * f1).endVertex();
        bufferbuilder.vertex(matrix4f, x + width, y + height, 0.0F).uv((u + uWidth) * f, (v + vHeight) * f1).endVertex();
        bufferbuilder.vertex(matrix4f, x + width, y, 0.0F).uv((u + uWidth) * f, v * f1).endVertex();
        bufferbuilder.vertex(matrix4f, x, y, 0.0F).uv(u * f, v * f1).endVertex();
        BufferUploader.drawWithShader(bufferbuilder.end());
    }

    public static void drawCenteredString(GuiGraphics guiGraphics, Font font, String text, float x, float y, int color, boolean dropShadow) {
        drawString(guiGraphics, font, text, x - font.width(text) / 2f, y, color, dropShadow);
    }

    public static float drawString(GuiGraphics guiGraphics, Font font, String text, float x, float y, int color, boolean dropShadow) {
        int i = font.drawInBatch(
                text, x, y, color, dropShadow, guiGraphics.pose().last().pose(), guiGraphics.bufferSource(),
                Font.DisplayMode.NORMAL, 0, 15728880, font.isBidirectional()
        );
        guiGraphics.flush();
        return i;
    }

    public static void drawRect(GuiGraphics guiGraphics, float left, float top, float right, float bottom, int color) {
        if (left < right) {
            float i = left;
            left = right;
            right = i;
        }

        if (top < bottom) {
            float j = top;
            top = bottom;
            bottom = j;
        }

        float f3 = (float) (color >> 24 & 255) / 255.0F;
        float f  = (float) (color >> 16 & 255) / 255.0F;
        float f1 = (float) (color >> 8 & 255) / 255.0F;
        float f2 = (float) (color & 255) / 255.0F;
        guiGraphics.flush();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        Matrix4f      matrix4f      = guiGraphics.pose().last().pose();
        BufferBuilder bufferbuilder = Tesselator.getInstance().getBuilder();
        bufferbuilder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        bufferbuilder.vertex(matrix4f, left, bottom, 0.0F).color(f, f1, f2, f3).endVertex();
        bufferbuilder.vertex(matrix4f, right, bottom, 0.0F).color(f, f1, f2, f3).endVertex();
        bufferbuilder.vertex(matrix4f, right, top, 0.0F).color(f, f1, f2, f3).endVertex();
        bufferbuilder.vertex(matrix4f, left, top, 0.0F).color(f, f1, f2, f3).endVertex();
        BufferUploader.drawWithShader(bufferbuilder.end());
        RenderSystem.disableBlend();
    }

    public static void enableBrightItemLighting() {
        RenderSystem.setupGui3DDiffuseLighting(LIGHT0_POS, LIGHT1_POS);
    }

    public static void disableBrightItemLighting() {
        Lighting.setupFor3DItems();
    }

    public static void drawGradientRect(GuiGraphics guiGraphics, int zLevel, float left, float top, float right, float bottom, int startColor, int endColor) {
        float startAlpha = (float) (startColor >> 24 & 255) / 255.0F;
        float startRed   = (float) (startColor >> 16 & 255) / 255.0F;
        float startGreen = (float) (startColor >> 8 & 255) / 255.0F;
        float startBlue  = (float) (startColor & 255) / 255.0F;
        float endAlpha   = (float) (endColor >> 24 & 255) / 255.0F;
        float endRed     = (float) (endColor >> 16 & 255) / 255.0F;
        float endGreen   = (float) (endColor >> 8 & 255) / 255.0F;
        float endBlue    = (float) (endColor & 255) / 255.0F;

        guiGraphics.flush();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);

        Matrix4f      matrix4f = guiGraphics.pose().last().pose();
        BufferBuilder buffer   = Tesselator.getInstance().getBuilder();
        buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        buffer.vertex(matrix4f, right, top, (float) zLevel).color(startRed, startGreen, startBlue, startAlpha).endVertex();
        buffer.vertex(matrix4f, left, top, (float) zLevel).color(startRed, startGreen, startBlue, startAlpha).endVertex();
        buffer.vertex(matrix4f, left, bottom, (float) zLevel).color(endRed, endGreen, endBlue, endAlpha).endVertex();
        buffer.vertex(matrix4f, right, bottom, (float) zLevel).color(endRed, endGreen, endBlue, endAlpha).endVertex();
        BufferUploader.drawWithShader(buffer.end());

        RenderSystem.disableBlend();
    }

    public static void drawTooltip(GuiGraphics guiGraphics, @Nullable String line, Minecraft mc, int mouseX, int mouseY, FontSize fontSize) {
        if (line != null && !line.isEmpty()) {
            float scale        = fontSize.getScale();
            float inverseScale = 1.0F / scale;

            PoseStack pose = guiGraphics.pose();
            pose.pushPose();
            RenderSystem.disableDepthTest();

            pose.scale(scale, scale, 1.0F);
            Font font = mc.font;

            mouseX = (int) (mouseX * inverseScale);
            mouseY = (int) (mouseY * inverseScale);

            int tooltipX = mouseX + (int) (12 * scale);
            int tooltipY = mouseY - (int) (3 * scale);

            float tooltipTextWidth = Math.max(0, font.width(line));
            float tooltipHeight    = font.lineHeight;

            int backgroundColor  = 0xF0100010;
            int borderColorStart = 0x505000FF;
            int borderColorEnd   = (borderColorStart & 0xFEFEFE) >> 1 | borderColorStart & 0xFF000000;
            int zLevel           = 300;

            float borderSize  = 3;
            float borderSize2 = 4;

            float screenW = mc.getWindow().getGuiScaledWidth() * inverseScale;
            float screenH = mc.getWindow().getGuiScaledHeight() * inverseScale;

            if (tooltipX + tooltipTextWidth + borderSize > screenW) tooltipX = (int) (screenW - tooltipTextWidth - borderSize);
            if (tooltipX - borderSize2 < 0) tooltipX = (int) borderSize2;
            if (tooltipY + tooltipHeight + borderSize > screenH) tooltipY = (int) (screenH - tooltipHeight - borderSize);
            if (tooltipY - borderSize2 < 0) tooltipY = (int) borderSize2;

            MGuiRenderHelper.drawGradientRect(
                    guiGraphics,
                    zLevel,
                    tooltipX - borderSize,
                    tooltipY - borderSize2,
                    tooltipX + tooltipTextWidth + borderSize,
                    tooltipY - borderSize,
                    backgroundColor, backgroundColor
            );
            MGuiRenderHelper.drawGradientRect(
                    guiGraphics,
                    zLevel,
                    tooltipX - borderSize,
                    tooltipY + tooltipHeight + borderSize,
                    tooltipX + tooltipTextWidth + borderSize,
                    tooltipY + tooltipHeight + borderSize2,
                    backgroundColor, backgroundColor
            );
            MGuiRenderHelper.drawGradientRect(
                    guiGraphics,
                    zLevel,
                    tooltipX - borderSize2,
                    tooltipY - borderSize,
                    tooltipX - borderSize,
                    tooltipY + tooltipHeight + borderSize,
                    backgroundColor, backgroundColor
            );
            MGuiRenderHelper.drawGradientRect(
                    guiGraphics,
                    zLevel,
                    tooltipX + tooltipTextWidth + borderSize,
                    tooltipY - borderSize,
                    tooltipX + tooltipTextWidth + borderSize2,
                    tooltipY + tooltipHeight + borderSize,
                    backgroundColor, backgroundColor
            );
            MGuiRenderHelper.drawGradientRect(
                    guiGraphics,
                    zLevel,
                    tooltipX - borderSize,
                    tooltipY - borderSize,
                    tooltipX + tooltipTextWidth + borderSize,
                    tooltipY + tooltipHeight + borderSize,
                    backgroundColor, backgroundColor
            );
            MGuiRenderHelper.drawGradientRect(
                    guiGraphics,
                    zLevel,
                    tooltipX - borderSize,
                    tooltipY - borderSize,
                    tooltipX + tooltipTextWidth + borderSize,
                    tooltipY - borderSize + 1,
                    borderColorStart, borderColorStart
            );
            MGuiRenderHelper.drawGradientRect(
                    guiGraphics,
                    zLevel,
                    tooltipX - borderSize,
                    tooltipY + tooltipHeight + borderSize - 1,
                    tooltipX + tooltipTextWidth + borderSize,
                    tooltipY + tooltipHeight + borderSize,
                    borderColorEnd, borderColorEnd
            );
            MGuiRenderHelper.drawGradientRect(
                    guiGraphics,
                    zLevel,
                    tooltipX - borderSize,
                    tooltipY - borderSize + 1,
                    tooltipX - borderSize + 1,
                    tooltipY + tooltipHeight + borderSize - 1,
                    borderColorStart, borderColorEnd
            );
            MGuiRenderHelper.drawGradientRect(
                    guiGraphics,
                    zLevel,
                    tooltipX + tooltipTextWidth + borderSize - 1,
                    tooltipY - borderSize + 1,
                    tooltipX + tooltipTextWidth + borderSize,
                    tooltipY + tooltipHeight + borderSize - 1,
                    borderColorStart, borderColorEnd
            );

            MGuiRenderHelper.drawString(guiGraphics, font, line, tooltipX, tooltipY, -1, true);

            RenderSystem.enableDepthTest();
            pose.popPose();
        }
    }

    public static float calculateFlowComponentX(IGuiVector parentDefaultSize, IGuiVector parentContentSize, float childPixel) {
        return parentContentSize.x() * childPixel / parentDefaultSize.x();
    }

    public static float calculateFlowComponentY(IGuiVector parentDefaultSize, IGuiVector parentContentSize, float childPixel) {
        return parentContentSize.y() * childPixel / parentDefaultSize.y();
    }

    public static void calculateFlowComponentVector(
            MutableGuiVector target,
            IGuiVector parentDefaultSize, IGuiVector parentContentSize, IGuiVector childSize
    ) {
        target.withX(calculateFlowComponentX(parentDefaultSize, parentContentSize, childSize.x()));
        target.withY(calculateFlowComponentY(parentDefaultSize, parentContentSize, childSize.y()));
    }

    public static void calculateFlowComponentShape(
            MutableGuiShape target,
            IGuiVector parentDefault, IGuiVector parentCurrent, IGuiShape childTemplate, GuiScaleRules rules, IGuiShape available
    ) {
        if (rules.isFixed()) {
            target.withShape(childTemplate);
            return;
        }
        if (rules.isParent()) {
            target.withShape(available);
            return;
        }

        target.withX(childTemplate.x());
        target.withY(childTemplate.y());
        target.withWidth(childTemplate.width());
        target.withHeight(childTemplate.height());

        calculateFlowComponentVector(target.size(), parentDefault, parentCurrent, target.size());

        if (rules.isParentHorizontal()) target.withWidth(available.width());
        if (rules.isParentVertical()) target.withHeight(available.height());

        float aspect = childTemplate.height() > 0 ? childTemplate.width() / childTemplate.height() : 1f;
        if (rules.isOriginVertical()) target.withWidth(target.height() * aspect);
        else if (rules.isOriginHorizontal()) target.withHeight(target.width() / aspect);

        if (rules.isFixedHorizontal()) target.withX(childTemplate.x()).withWidth(childTemplate.width());
        if (rules.isFixedVertical()) target.withY(childTemplate.y()).withHeight(childTemplate.height());

        target.offset(available.x(), available.y());
    }

    public static void measureChildWithMargin(
            IGuiVector parentDefaultSize, IGuiVector parentContentSize, float availW, float availH,
            MGuiElement<?> child, GuiMargin margin,
            @Nullable float[] marginResult, MutableGuiVector measureResult
    ) {
        float ml = calculateFlowComponentX(parentDefaultSize, parentContentSize, margin.getLeft());
        float mt = calculateFlowComponentY(parentDefaultSize, parentContentSize, margin.getTop());
        float mr = calculateFlowComponentX(parentDefaultSize, parentContentSize, margin.getRight());
        float mb = calculateFlowComponentY(parentDefaultSize, parentContentSize, margin.getBottom());

        if (marginResult != null && marginResult.length >= 4) {
            marginResult[0] = ml;
            marginResult[1] = mt;
            marginResult[2] = mr;
            marginResult[3] = mb;
        }

        float childAvailW = Math.max(0, availW - ml - mr);
        float childAvailH = Math.max(0, availH - mt - mb);

        child.measurePreferred(parentDefaultSize, parentContentSize, childAvailW, childAvailH, measureResult);
    }

    public static void checkFixedScaleRules(IGuiVector parentDefaultSize, IGuiVector parentContentSize, float suggestedX, float suggestedY, MutableGuiVector result, GuiScaleRules scaleRules, MutableGuiShape elementShape) {
        if (scaleRules.isParent()) {
            result.withX(suggestedX);
            result.withY(suggestedY);
        } else {
            calculateFlowComponentVector(result, parentDefaultSize, parentContentSize, result);

            if (scaleRules.isParentHorizontal()) result.withX(suggestedX);
            if (scaleRules.isParentVertical()) result.withY(suggestedY);

            float aspect = elementShape.height() > 0 ? elementShape.width() / elementShape.height() : 1f;
            if (scaleRules.isOriginVertical()) result.withX(result.y() * aspect);
            else if (scaleRules.isOriginHorizontal()) result.withY(result.x() / aspect);
        }
    }

    public static void measurePreferredWithScaleRules(IGuiVector parentDefaultSize, IGuiVector parentContentSize, float suggestedX, float suggestedY, MutableGuiVector result, MutableGuiShape elementShape, GuiScaleRules scaleRules) {
        result.withX(elementShape.width());
        result.withY(elementShape.height());

        boolean fullFixedOrParent = scaleRules.isFixed() || scaleRules.isParent();

        if (!scaleRules.isFixed()) {
            checkFixedScaleRules(parentDefaultSize, parentContentSize, suggestedX, suggestedY, result, scaleRules, elementShape);
        }

        if (!fullFixedOrParent) {
            if (scaleRules.isFixedHorizontal()) result.withX(elementShape.width());
            if (scaleRules.isFixedVertical()) result.withY(elementShape.height());
        }
    }

    public static void addPaddingToPreferred(IGuiVector parentDefaultSize, IGuiVector parentContentSize, MutableGuiVector result, @Nullable GuiPadding pad, GuiScaleRules scaleRules) {
        if (pad != null) {
            float padL = calculateFlowComponentX(parentDefaultSize, parentContentSize, pad.getLeft());
            float padR = calculateFlowComponentX(parentDefaultSize, parentContentSize, pad.getRight());
            float padT = calculateFlowComponentY(parentDefaultSize, parentContentSize, pad.getTop());
            float padB = calculateFlowComponentY(parentDefaultSize, parentContentSize, pad.getBottom());

            if (!scaleRules.isParentHorizontal() && !scaleRules.isFixedHorizontal()) {
                result.withX(result.x() + padL + padR);
            }
            if (!scaleRules.isParentVertical() && !scaleRules.isFixedVertical()) {
                result.withY(result.y() + padT + padB);
            }
        }
    }

    public static class ScissorState {
        public boolean enabled;
        public int     x, y, width, height;
    }

    private static final int       MAX_SCISSOR_DEPTH = 32;
    private static final int[]     scissorStackX     = new int[MAX_SCISSOR_DEPTH];
    private static final int[]     scissorStackY     = new int[MAX_SCISSOR_DEPTH];
    private static final int[]     scissorStackW     = new int[MAX_SCISSOR_DEPTH];
    private static final int[]     scissorStackH     = new int[MAX_SCISSOR_DEPTH];
    private static       int       scissorDepth      = 0;
    private static final IntBuffer SCISSOR_BUFFER    = BufferUtils.createIntBuffer(16);

    private static boolean frameScissorCached = false;
    private static int     cachedBaseX, cachedBaseY, cachedBaseW, cachedBaseH;

    public static void beginFrame() {
        scissorDepth = 0;
        frameScissorCached = GL11.glIsEnabled(GL11.GL_SCISSOR_TEST);
        if (frameScissorCached) {
            SCISSOR_BUFFER.clear();
            GL11.glGetIntegerv(GL11.GL_SCISSOR_BOX, SCISSOR_BUFFER);
            cachedBaseX = SCISSOR_BUFFER.get(0);
            cachedBaseY = SCISSOR_BUFFER.get(1);
            cachedBaseW = SCISSOR_BUFFER.get(2);
            cachedBaseH = SCISSOR_BUFFER.get(3);
        }
    }

    public static void pushScissor(int x, int y, int width, int height, ScissorState state) {
        state.enabled = GL11.glIsEnabled(GL11.GL_SCISSOR_TEST);

        if (state.enabled && scissorDepth == 0) {
            if (frameScissorCached) {
                scissorStackX[0] = cachedBaseX;
                scissorStackY[0] = cachedBaseY;
                scissorStackW[0] = cachedBaseW;
                scissorStackH[0] = cachedBaseH;
            } else {
                Minecraft mc = Minecraft.getInstance();
                scissorStackX[0] = 0;
                scissorStackY[0] = 0;
                scissorStackW[0] = mc.getWindow().getWidth();
                scissorStackH[0] = mc.getWindow().getHeight();
            }
            scissorDepth = 1;
        }

        int targetX = x, targetY = y, targetW = width, targetH = height;

        if (scissorDepth > 0) {
            int pX = scissorStackX[scissorDepth - 1];
            int pY = scissorStackY[scissorDepth - 1];
            int pW = scissorStackW[scissorDepth - 1];
            int pH = scissorStackH[scissorDepth - 1];

            int right = Math.min(x + width, pX + pW);
            int top   = Math.min(y + height, pY + pH);
            targetX = Math.max(x, pX);
            targetY = Math.max(y, pY);
            targetW = Math.max(0, right - targetX);
            targetH = Math.max(0, top - targetY);
        }

        if (scissorDepth < MAX_SCISSOR_DEPTH) {
            scissorStackX[scissorDepth] = targetX;
            scissorStackY[scissorDepth] = targetY;
            scissorStackW[scissorDepth] = targetW;
            scissorStackH[scissorDepth] = targetH;
            scissorDepth++;
        } else {
            Mousecore.getInstance().getLogger().atWarn()
                    .withPrefix(LogPrefixes.GUI_RENDER)
                    .withStyle(ConsoleColor.YELLOW)
                    .log("Scissor stack overflow (max depth {0})", MAX_SCISSOR_DEPTH);
        }

        RenderSystem.enableScissor(targetX, targetY, targetW, targetH);
    }

    public static void popScissor(ScissorState state) {
        if (scissorDepth > 0) scissorDepth--;

        if (scissorDepth > 0) {
            RenderSystem.enableScissor(
                    scissorStackX[scissorDepth - 1],
                    scissorStackY[scissorDepth - 1],
                    scissorStackW[scissorDepth - 1],
                    scissorStackH[scissorDepth - 1]
            );
        } else if (!state.enabled) RenderSystem.disableScissor();
    }
}