/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.core.client.gui.component;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import ru.mousecray.mousecore.api.anno.MethodReturnsNonnullByDefault;
import ru.mousecray.mousecore.core.Mousecore;
import ru.mousecray.mousecore.core.MousecoreConfigImpl;
import ru.mousecray.mousecore.core.client.gui.MGuiElement;
import ru.mousecray.mousecore.core.client.gui.MGuiLabel;
import ru.mousecray.mousecore.core.client.gui.MGuiPanel;
import ru.mousecray.mousecore.core.client.gui.MGuiScrollPanel;
import ru.mousecray.mousecore.core.client.gui.component.state.MGuiElementState;
import ru.mousecray.mousecore.core.client.gui.component.texture.MGuiTexture;
import ru.mousecray.mousecore.core.client.gui.component.texture.MGuiTextureScaleRules;
import ru.mousecray.mousecore.core.client.gui.container.MGuiGridPanel;
import ru.mousecray.mousecore.core.client.gui.container.MGuiLinearPanel;
import ru.mousecray.mousecore.core.client.gui.control.MGuiScrollbar;
import ru.mousecray.mousecore.core.client.gui.control.base.MGuiBaseSlider;
import ru.mousecray.mousecore.core.client.gui.dim.GuiShape;
import ru.mousecray.mousecore.core.client.gui.dim.GuiVector;
import ru.mousecray.mousecore.core.client.gui.dim.IGuiShape;
import ru.mousecray.mousecore.core.client.gui.dim.IGuiVector;
import ru.mousecray.mousecore.core.client.gui.dim.layout.*;

import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@ParametersAreNonnullByDefault
@MethodReturnsNonnullByDefault
public class MGuiDebugRenderer {
    private static final int COLOR_SCREEN_SHAPE   = 0xB0FFAA00;
    private static final int COLOR_SCREEN_CONTENT = 0xD0FFD54F;
    private static final int COLOR_MARGIN_FILL    = 0x28FF8800;
    private static final int COLOR_MARGIN_BORDER  = 0xB0FF8800;
    private static final int COLOR_BOUNDS_BORDER  = 0xD000FF66;
    private static final int COLOR_PADDING_FILL   = 0x284488FF;
    private static final int COLOR_PADDING_BORDER = 0x904488FF;
    private static final int COLOR_INNER_BORDER   = 0xD0FF44AA;
    private static final int COLOR_GRID_CELL      = 0xB000E5FF;

    private static final int COLOR_SIZE_HIGHLIGHT = 0xFFFFFF55;
    private static final int COLOR_SIZE_ARROW     = 0xFF00FFFF;
    private static final int COLOR_SIZE_DOT       = 0xFFFF3333;
    private static final int COLOR_TEXT_BG        = 0xCC101018;
    private static final int COLOR_TEXT_BORDER    = 0xFF555577;
    private static final int COLOR_TEXT_MAIN      = 0xFFEAEAEA;
    private static final int COLOR_TEXT_ACCENT    = 0xFF77DDFF;
    private static final int COLOR_TEXT_HINT      = 0xFFAAAAAA;

    private final List<MGuiElement<?>> hoveredChain = new ArrayList<>();
    private final List<String>         layoutLines  = new ArrayList<>();
    private final StringBuilder        sb           = new StringBuilder(128);

    @Nullable private MGuiElement<?> lastDeepestHovered;
    private           int            depthOffset;
    private           boolean        wasShiftDown;
    private           boolean        wasAltDown;

    public void renderDebug(
            GuiGraphics guiGraphics,
            Minecraft mc,
            @Nullable MGuiPanel<?> rootPanel,
            GuiVector guiDefaultSize,
            GuiShape guiShape,
            GuiShape guiContentShape,
            int mouseX,
            int mouseY
    ) {
        MousecoreConfigImpl cfg        = Mousecore.getInstance().getConfig();
        boolean             showPad    = cfg.GUI_DEBUG_CONTAINERS_PAD.isTrue();
        boolean             showLegend = cfg.GUI_DEBUG_CONTAINERS_LEGEND.isTrue();
        boolean             showSize   = cfg.GUI_DEBUG_CONTAINERS_SIZE.isTrue();
        boolean             showLayout = cfg.GUI_DEBUG_CONTAINERS_LAYOUT.isTrue();

        if (!showPad && !showLegend && !showSize && !showLayout) return;

        PoseStack pose = guiGraphics.pose();
        pose.pushPose();
        pose.translate(0.0F, 0.0F, 400.0F);
        RenderSystem.disableDepthTest();

        Font font = mc.font;

        if (showPad) {
            drawOutline(guiGraphics, guiShape.x(), guiShape.y(), guiShape.width(), guiShape.height(), 1.0F, COLOR_SCREEN_SHAPE);
            drawOutline(guiGraphics, guiContentShape.x(), guiContentShape.y(), guiContentShape.width(), guiContentShape.height(), 1.0F, COLOR_SCREEN_CONTENT);
            if (rootPanel != null) {
                renderElementPadRecursive(guiGraphics, rootPanel, guiDefaultSize, guiContentShape.size());
            }
        }

        if (showLegend) {
            renderLegend(guiGraphics, font);
        }

        if ((showSize || showLayout) && rootPanel != null) {
            hoveredChain.clear();
            collectHoveredChain(rootPanel, mouseX, mouseY, hoveredChain);

            MGuiElement<?> deepest = hoveredChain.isEmpty() ? null : hoveredChain.get(0);
            if (deepest != lastDeepestHovered) {
                lastDeepestHovered = deepest;
                depthOffset = 0;
            }

            boolean shiftDown = Screen.hasShiftDown();
            boolean altDown   = Screen.hasAltDown();

            if (!hoveredChain.isEmpty()) {
                if (shiftDown && !wasShiftDown) depthOffset++;
                if (altDown && !wasAltDown) depthOffset--;
                if (depthOffset < 0) depthOffset = 0;
                if (depthOffset >= hoveredChain.size()) depthOffset = hoveredChain.size() - 1;

                MGuiElement<?> selected = hoveredChain.get(depthOffset);

                if (showSize) {
                    renderSelectedSizeAndCoords(guiGraphics, font, selected, guiGraphics.guiWidth(), guiGraphics.guiHeight());
                }

                if (showLayout) {
                    renderLayoutInfo(guiGraphics, font, selected, guiDefaultSize, guiContentShape.size(), mouseX, mouseY, guiGraphics.guiWidth(), guiGraphics.guiHeight());
                } else {
                    renderSwitchHintOnly(guiGraphics, font, selected, mouseX, mouseY, guiGraphics.guiWidth(), guiGraphics.guiHeight());
                }
            }

            wasShiftDown = shiftDown;
            wasAltDown = altDown;
        } else {
            wasShiftDown = Screen.hasShiftDown();
            wasAltDown = Screen.hasAltDown();
        }

        RenderSystem.enableDepthTest();
        pose.popPose();
    }

    private void renderElementPadRecursive(GuiGraphics guiGraphics, MGuiElement<?> element, IGuiVector defSize, IGuiVector contentSize) {
        IGuiShape calc  = element.getCalculatedShape();
        IGuiShape inner = element.getCalculatedInnerShape();

        float x = calc.x();
        float y = calc.y();
        float w = calc.width();
        float h = calc.height();

        GuiMargin margin = element.getCore().getLayoutParams().margin;
        float     ml     = MGuiRenderHelper.calculateFlowComponentX(defSize, contentSize, margin.getLeft());
        float     mt     = MGuiRenderHelper.calculateFlowComponentY(defSize, contentSize, margin.getTop());
        float     mr     = MGuiRenderHelper.calculateFlowComponentX(defSize, contentSize, margin.getRight());
        float     mb     = MGuiRenderHelper.calculateFlowComponentY(defSize, contentSize, margin.getBottom());

        if (ml > 0 || mt > 0 || mr > 0 || mb > 0) {
            if (mt > 0) MGuiRenderHelper.drawRect(guiGraphics, x - ml, y - mt, x + w + mr, y, COLOR_MARGIN_FILL);
            if (mb > 0) MGuiRenderHelper.drawRect(guiGraphics, x - ml, y + h, x + w + mr, y + h + mb, COLOR_MARGIN_FILL);
            if (ml > 0) MGuiRenderHelper.drawRect(guiGraphics, x - ml, y, x, y + h, COLOR_MARGIN_FILL);
            if (mr > 0) MGuiRenderHelper.drawRect(guiGraphics, x + w, y, x + w + mr, y + h, COLOR_MARGIN_FILL);
            drawOutline(guiGraphics, x - ml, y - mt, w + ml + mr, h + mt + mb, 1.0F, COLOR_MARGIN_BORDER);
        }

        drawOutline(guiGraphics, x, y, w, h, 1.0F, COLOR_BOUNDS_BORDER);

        float ix = inner.x();
        float iy = inner.y();
        float iw = inner.width();
        float ih = inner.height();

        if (ix > x || iy > y || (x + w) > (ix + iw) || (y + h) > (iy + ih)) {
            if (iy > y) MGuiRenderHelper.drawRect(guiGraphics, x, y, x + w, iy, COLOR_PADDING_FILL);
            if (y + h > iy + ih) MGuiRenderHelper.drawRect(guiGraphics, x, iy + ih, x + w, y + h, COLOR_PADDING_FILL);
            if (ix > x) MGuiRenderHelper.drawRect(guiGraphics, x, iy, ix, iy + ih, COLOR_PADDING_FILL);
            if (x + w > ix + iw) MGuiRenderHelper.drawRect(guiGraphics, ix + iw, iy, x + w, iy + ih, COLOR_PADDING_FILL);
            drawOutline(guiGraphics, ix, iy, iw, ih, 1.0F, COLOR_PADDING_BORDER);
        }

        drawOutline(guiGraphics, ix, iy, iw, ih, 1.0F, COLOR_INNER_BORDER);

        if (element instanceof MGuiGridPanel grid) {
            int   rows       = grid.getGridRows();
            int   cols       = grid.getGridCols();
            float scaledGapX = MGuiRenderHelper.calculateFlowComponentX(defSize, contentSize, grid.getGridGapX());
            float scaledGapY = MGuiRenderHelper.calculateFlowComponentY(defSize, contentSize, grid.getGridGapY());
            float availW     = iw - scaledGapX * (cols - 1);
            float availH     = ih - scaledGapY * (rows - 1);
            float cellW      = Math.max(0, availW / cols);
            float cellH      = Math.max(0, availH / rows);

            for (int r = 0; r < rows; r++) {
                for (int c = 0; c < cols; c++) {
                    float cx = ix + c * (cellW + scaledGapX);
                    float cy = iy + r * (cellH + scaledGapY);
                    drawOutline(guiGraphics, cx, cy, cellW, cellH, 1.0F, COLOR_GRID_CELL);
                }
            }
        }

        if (element instanceof MGuiPanel<?> panel) {
            for (MGuiElement<?> child : panel.getChildren()) {
                renderElementPadRecursive(guiGraphics, child, defSize, contentSize);
            }
        } else if (element instanceof MGuiScrollPanel<?> scrollPanel) {
            MGuiPanel<?> content = scrollPanel.getContent();
            if (content != null) renderElementPadRecursive(guiGraphics, content, defSize, contentSize);
            renderElementPadRecursive(guiGraphics, scrollPanel.getScrollbar(), defSize, contentSize);
        }
    }

    private void renderLegend(GuiGraphics guiGraphics, Font font) {
        int pad   = 4;
        int lineH = font.lineHeight + 2;
        int count = 7;

        int maxTextW = Math.max(
                font.width("Screen Content"),
                Math.max(font.width("Grid Cell"), font.width("Screen Shape"))
        );
        int boxX = 4;
        int boxY = 4;
        int boxW = pad * 2 + 12 + maxTextW;
        int boxH = pad * 2 + count * lineH - 2;

        MGuiRenderHelper.drawRect(guiGraphics, boxX, boxY, boxX + boxW, boxY + boxH, COLOR_TEXT_BG);
        drawOutline(guiGraphics, boxX, boxY, boxW, boxH, 1.0F, COLOR_TEXT_BORDER);

        int cy = boxY + pad;
        drawLegendEntry(guiGraphics, font, boxX + pad, cy, COLOR_SCREEN_SHAPE, "Screen Shape");
        cy += lineH;
        drawLegendEntry(guiGraphics, font, boxX + pad, cy, COLOR_SCREEN_CONTENT, "Screen Content");
        cy += lineH;
        drawLegendEntry(guiGraphics, font, boxX + pad, cy, COLOR_MARGIN_BORDER, "Margin");
        cy += lineH;
        drawLegendEntry(guiGraphics, font, boxX + pad, cy, COLOR_BOUNDS_BORDER, "Bounds");
        cy += lineH;
        drawLegendEntry(guiGraphics, font, boxX + pad, cy, COLOR_PADDING_BORDER, "Padding");
        cy += lineH;
        drawLegendEntry(guiGraphics, font, boxX + pad, cy, COLOR_INNER_BORDER, "Inner");
        cy += lineH;
        drawLegendEntry(guiGraphics, font, boxX + pad, cy, COLOR_GRID_CELL, "Grid Cell");
    }

    private void drawLegendEntry(GuiGraphics guiGraphics, Font font, int x, int y, int color, String label) {
        MGuiRenderHelper.drawRect(guiGraphics, x, y + 1, x + 7, y + 8, color);
        drawOutline(guiGraphics, x, y + 1, 7, 7, 1.0F, 0xFFFFFFFF);
        MGuiRenderHelper.drawString(guiGraphics, font, label, x + 11, y, COLOR_TEXT_MAIN, true);
    }

    private boolean collectHoveredChain(MGuiElement<?> element, int mouseX, int mouseY, List<MGuiElement<?>> outChain) {
        if (!element.getCalculatedShape().contains(mouseX, mouseY)) return false;

        if (element instanceof MGuiPanel<?> panel) {
            List<MGuiElement<?>> children = panel.getChildren();
            for (int i = children.size() - 1; i >= 0; i--) {
                if (collectHoveredChain(children.get(i), mouseX, mouseY, outChain)) {
                    outChain.add(element);
                    return true;
                }
            }
        } else if (element instanceof MGuiScrollPanel<?> scrollPanel) {
            if (collectHoveredChain(scrollPanel.getScrollbar(), mouseX, mouseY, outChain)) {
                outChain.add(element);
                return true;
            }
            MGuiPanel<?> content = scrollPanel.getContent();
            if (content != null && collectHoveredChain(content, mouseX, mouseY, outChain)) {
                outChain.add(element);
                return true;
            }
        }

        outChain.add(element);
        return true;
    }

    private void renderSelectedSizeAndCoords(GuiGraphics guiGraphics, Font font, MGuiElement<?> element, int screenW, int screenH) {
        IGuiShape calc = element.getCalculatedShape();
        IGuiShape orig = element.getShape();

        float x = calc.x();
        float y = calc.y();
        float w = calc.width();
        float h = calc.height();

        drawOutline(guiGraphics, x, y, w, h, 1.0F, COLOR_SIZE_HIGHLIGHT);

        MGuiRenderHelper.drawRect(guiGraphics, x - 2.5F, y - 2.5F, x + 2.5F, y + 2.5F, COLOR_SIZE_DOT);
        drawOutline(guiGraphics, x - 2.5F, y - 2.5F, 5.0F, 5.0F, 1.0F, 0xFF000000);

        String coordText = String.format(Locale.ROOT, "(%.1f, %.1f) [%.1f, %.1f]", x, y, orig.x(), orig.y());
        int    coordW    = font.width(coordText) + 4;
        int    coordH    = font.lineHeight + 2;
        float  coordX    = clampFloat(x + 4, 2, screenW - coordW - 2);
        float  coordY    = y - coordH - 3 >= 2 ? y - coordH - 3 : y + 4;
        drawBadge(guiGraphics, font, coordText, coordX, coordY, coordW, coordH, COLOR_SIZE_DOT);

        float wArrowY = (y + h + 8 <= screenH - 14) ? (y + h + 6) : Math.max(12, y - 8);
        drawHorizontalDoubleArrow(guiGraphics, x, x + w, wArrowY, COLOR_SIZE_ARROW);

        String wText   = String.format(Locale.ROOT, "W: %.1f (%.1f)", w, orig.width());
        int    wTextW  = font.width(wText) + 4;
        int    wTextH  = font.lineHeight + 2;
        float  wLabelX = clampFloat(x + (w - wTextW) / 2.0F, 2, screenW - wTextW - 2);
        float  wLabelY = (wArrowY >= y + h) ? wArrowY + 3 : Math.max(2, wArrowY - wTextH - 3);
        drawBadge(guiGraphics, font, wText, wLabelX, wLabelY, wTextW, wTextH, COLOR_SIZE_ARROW);

        float hArrowX = (x + w + 8 <= screenW - 60) ? (x + w + 6) : Math.max(12, x - 8);
        drawVerticalDoubleArrow(guiGraphics, hArrowX, y, y + h, COLOR_SIZE_ARROW);

        String hText   = String.format(Locale.ROOT, "H: %.1f (%.1f)", h, orig.height());
        int    hTextW  = font.width(hText) + 4;
        int    hTextH  = font.lineHeight + 2;
        float  hLabelX = (hArrowX >= x + w) ? hArrowX + 3 : Math.max(2, hArrowX - hTextW - 3);
        float  hLabelY = clampFloat(y + (h - hTextH) / 2.0F, 2, screenH - hTextH - 2);
        drawBadge(guiGraphics, font, hText, hLabelX, hLabelY, hTextW, hTextH, COLOR_SIZE_ARROW);
    }

    private void drawBadge(GuiGraphics guiGraphics, Font font, String text, float x, float y, int w, int h, int borderColor) {
        MGuiRenderHelper.drawRect(guiGraphics, x, y, x + w, y + h, COLOR_TEXT_BG);
        drawOutline(guiGraphics, x, y, w, h, 1.0F, borderColor);
        MGuiRenderHelper.drawString(guiGraphics, font, text, x + 2, y + 1.5F, COLOR_TEXT_MAIN, true);
    }

    private void drawHorizontalDoubleArrow(GuiGraphics guiGraphics, float x1, float x2, float y, int color) {
        if (x2 < x1) {
            float t = x1;
            x1 = x2;
            x2 = t;
        }
        MGuiRenderHelper.drawRect(guiGraphics, x1, y, x2, y + 1.0F, color);
        MGuiRenderHelper.drawRect(guiGraphics, x1, y - 3.0F, x1 + 1.0F, y + 4.0F, color);
        MGuiRenderHelper.drawRect(guiGraphics, x2 - 1.0F, y - 3.0F, x2, y + 4.0F, color);

        float tip = Math.min(4.0F, (x2 - x1) / 3.0F);
        for (int i = 1; i <= (int) tip; i++) {
            MGuiRenderHelper.drawRect(guiGraphics, x1 + i, y - i, x1 + i + 1.0F, y + i + 1.0F, color);
            MGuiRenderHelper.drawRect(guiGraphics, x2 - i - 1.0F, y - i, x2 - i, y + i + 1.0F, color);
        }
    }

    private void drawVerticalDoubleArrow(GuiGraphics guiGraphics, float x, float y1, float y2, int color) {
        if (y2 < y1) {
            float t = y1;
            y1 = y2;
            y2 = t;
        }
        MGuiRenderHelper.drawRect(guiGraphics, x, y1, x + 1.0F, y2, color);
        MGuiRenderHelper.drawRect(guiGraphics, x - 3.0F, y1, x + 4.0F, y1 + 1.0F, color);
        MGuiRenderHelper.drawRect(guiGraphics, x - 3.0F, y2 - 1.0F, x + 4.0F, y2, color);

        float tip = Math.min(4.0F, (y2 - y1) / 3.0F);
        for (int i = 1; i <= (int) tip; i++) {
            MGuiRenderHelper.drawRect(guiGraphics, x - i, y1 + i, x + i + 1.0F, y1 + i + 1.0F, color);
            MGuiRenderHelper.drawRect(guiGraphics, x - i, y2 - i - 1.0F, x + i + 1.0F, y2 - i, color);
        }
    }

    private void renderSwitchHintOnly(GuiGraphics guiGraphics, Font font, MGuiElement<?> selected, int mouseX, int mouseY, int screenW, int screenH) {
        if (hoveredChain.size() <= 1) return;
        String hint = buildSwitchHint(selected);
        int    w    = font.width(hint) + 8;
        int    h    = font.lineHeight + 6;
        float  x    = clampFloat(mouseX + 12, 4, screenW - w - 4);
        float  y    = clampFloat(mouseY + 12, 4, screenH - h - 4);

        MGuiRenderHelper.drawRect(guiGraphics, x, y, x + w, y + h, COLOR_TEXT_BG);
        drawOutline(guiGraphics, x, y, w, h, 1.0F, COLOR_TEXT_BORDER);
        MGuiRenderHelper.drawString(guiGraphics, font, hint, x + 4, y + 3, COLOR_TEXT_HINT, true);
    }

    private void renderLayoutInfo(
            GuiGraphics guiGraphics,
            Font font,
            MGuiElement<?> element,
            IGuiVector defSize,
            IGuiVector contentSize,
            int mouseX,
            int mouseY,
            int screenW,
            int screenH
    ) {
        layoutLines.clear();

        layoutLines.add(element.getClass().getSimpleName() + " [id=" + element.getId()
                + ", vis=" + element.isVisible() + ", en=" + element.isEnabled() + "]");

        if (hoveredChain.size() > 1) {
            layoutLines.add(buildSwitchHint(element));
        }

        IGuiShape orig  = element.getShape();
        IGuiShape calc  = element.getCalculatedShape();
        IGuiShape inner = element.getCalculatedInnerShape();

        layoutLines.add(String.format(Locale.ROOT, "Orig: (%.1f, %.1f, %.1f x %.1f)", orig.x(), orig.y(), orig.width(), orig.height()));
        layoutLines.add(String.format(Locale.ROOT, "Calc: (%.1f, %.1f, %.1f x %.1f)", calc.x(), calc.y(), calc.width(), calc.height()));
        layoutLines.add(String.format(Locale.ROOT, "Inner: (%.1f, %.1f, %.1f x %.1f)", inner.x(), inner.y(), inner.width(), inner.height()));

        layoutLines.add("Scale: " + element.getScaleRules().getScaleTypes());

        GuiLayoutParams params = element.getCore().getLayoutParams();
        layoutLines.add(String.format(Locale.ROOT, "Anchor: %s | Offset: (%.1f, %.1f)",
                params.anchor, params.offset.x(), params.offset.y()));

        GuiMargin margin = params.margin;
        layoutLines.add(String.format(Locale.ROOT, "Margin(LTRB): %.1f, %.1f, %.1f, %.1f",
                margin.getLeft(), margin.getTop(), margin.getRight(), margin.getBottom()));

        if (params instanceof GridLayoutParams gridParams) {
            GridPos gp = gridParams.gridPos;
            layoutLines.add("GridPos: r=" + gp.row + ", c=" + gp.col + ", rSpan=" + gp.rowSpan + ", cSpan=" + gp.colSpan);
        }

        GuiPadding pad = element.getPadding();
        layoutLines.add(String.format(Locale.ROOT, "Padding(LTRB): %.1f, %.1f, %.1f, %.1f",
                pad.getLeft(), pad.getTop(), pad.getRight(), pad.getBottom()));

        if (element instanceof MGuiLinearPanel linear) {
            layoutLines.add("Linear: " + linear.getOrientation());
        } else if (element instanceof MGuiGridPanel grid) {
            layoutLines.add(String.format(Locale.ROOT, "Grid: %dx%d | Gaps: (%.1f, %.1f)",
                    grid.getGridRows(), grid.getGridCols(), grid.getGridGapX(), grid.getGridGapY()));
        } else if (element instanceof MGuiScrollPanel<?> scroll) {
            layoutLines.add(String.format(Locale.ROOT, "Scroll: %s | val=%.1f / %.1f | en=%s",
                    scroll.getOrientation(), scroll.getScrollValue(), scroll.getContentSize(), scroll.isScrollEnabled()));
        } else if (element instanceof MGuiScrollbar sb) {
            layoutLines.add(String.format(Locale.ROOT, "Scrollbar: %s | val=%.1f",
                    sb.getOrientation(), sb.getScrollValue()));
        } else if (element instanceof MGuiBaseSlider<?> slider) {
            layoutLines.add(String.format(Locale.ROOT, "Slider: %s | val=%d [%d..%d] (%.0f%%)",
                    slider.getOrientation(), slider.getValue(), slider.getMin(), slider.getMax(), slider.getProgress() * 100f));
        }

        if (element instanceof MGuiLabel<?> label) {
            layoutLines.add("Label centered: " + label.isCentered());
        }

        IGuiVector textOffset = element.getTextOffset();
        layoutLines.add(String.format(Locale.ROOT, "Font: %s x%.2f | TextOffset: (%.1f, %.1f)",
                element.getFontSize(), element.getTextScaleMultiplayer(), textOffset.x(), textOffset.y()));

        String text = element.getText();
        if (!text.isEmpty()) {
            String preview = text.length() > 24 ? text.substring(0, 24) + "..." : text;
            layoutLines.add("Text: \"" + preview.replace("\n", "\\n") + "\"");
        }

        sb.setLength(0);
        for (MGuiElementState st : MGuiElementState.values()) {
            if (element.getStateManager().has(st)) {
                if (sb.length() > 0) sb.append(", ");
                sb.append(st.name());
            }
        }
        layoutLines.add("States: [" + (sb.length() == 0 ? "NONE" : sb.toString()) + "]");

        int calcColor = element.getColorPack().getCalculatedColor(element.getStateManager(), element.getPackedFGColour());
        layoutLines.add(String.format(Locale.ROOT, "Color: #%08X", calcColor));

        List<MGuiTexture> textures = element.getTexturePack().getCalculatedTextures(element.getStateManager());
        if (textures.isEmpty()) {
            layoutLines.add("Textures: []");
        } else {
            layoutLines.add("Textures (" + textures.size() + "):");
            for (MGuiTexture tex : textures) {
                MGuiTextureScaleRules r = tex.getScaleRules();
                layoutLines.add(String.format(Locale.ROOT, " - %s [%.0f,%.0f %.0fx%.0f] %s/%s (%s/%s)",
                        tex.getTexture(),
                        tex.getStartPos().x(), tex.getStartPos().y(),
                        tex.getElementSize().x(), tex.getElementSize().y(),
                        r.getModeX(), r.getModeY(), r.getAnchorX(), r.getAnchorY()));
            }
        }

        int maxW = 0;
        for (String line : layoutLines) {
            int lw = font.width(line);
            if (lw > maxW) maxW = lw;
        }

        int   lineH  = font.lineHeight + 1;
        int   boxPad = 4;
        int   boxW   = maxW + boxPad * 2;
        int   boxH   = layoutLines.size() * lineH + boxPad * 2 - 1;
        float boxX   = mouseX + 12;
        float boxY   = mouseY + 12;

        if (boxX + boxW > screenW - 4) boxX = mouseX - boxW - 8;
        if (boxY + boxH > screenH - 4) boxY = screenH - boxH - 4;
        boxX = clampFloat(boxX, 4, Math.max(4, screenW - boxW - 4));
        boxY = clampFloat(boxY, 4, Math.max(4, screenH - boxH - 4));

        MGuiRenderHelper.drawRect(guiGraphics, boxX, boxY, boxX + boxW, boxY + boxH, COLOR_TEXT_BG);
        drawOutline(guiGraphics, boxX, boxY, boxW, boxH, 1.0F, COLOR_TEXT_BORDER);

        float curY = boxY + boxPad;
        for (int i = 0; i < layoutLines.size(); i++) {
            int color = i == 0 ? COLOR_TEXT_ACCENT : (i == 1 && hoveredChain.size() > 1 ? COLOR_TEXT_HINT : COLOR_TEXT_MAIN);
            MGuiRenderHelper.drawString(guiGraphics, font, layoutLines.get(i), boxX + boxPad, curY, color, true);
            curY += lineH;
        }
    }

    private String buildSwitchHint(MGuiElement<?> current) {
        StringBuilder hint = new StringBuilder();
        hint.append("[").append(depthOffset + 1).append("/").append(hoveredChain.size()).append("] ");
        boolean hasParent = depthOffset < hoveredChain.size() - 1;
        boolean hasChild  = depthOffset > 0;
        if (hasParent) {
            hint.append("Shift: ↑ ").append(hoveredChain.get(depthOffset + 1).getClass().getSimpleName());
        } else {
            hint.append("Shift: (Root)");
        }
        hint.append(" | ");
        if (hasChild) {
            hint.append("Alt: ↓ ").append(hoveredChain.get(depthOffset - 1).getClass().getSimpleName());
        } else {
            hint.append("Alt: (Top)");
        }
        return hint.toString();
    }

    private void drawOutline(GuiGraphics guiGraphics, float x, float y, float w, float h, float t, int color) {
        if (w <= 0 || h <= 0) return;
        MGuiRenderHelper.drawRect(guiGraphics, x, y, x + w, y + t, color);
        MGuiRenderHelper.drawRect(guiGraphics, x, y + h - t, x + w, y + h, color);
        MGuiRenderHelper.drawRect(guiGraphics, x, y + t, x + t, y + h - t, color);
        MGuiRenderHelper.drawRect(guiGraphics, x + w - t, y + t, x + w, y + h - t, color);
    }

    private float clampFloat(float v, float min, float max) {
        if (max < min) return min;
        return Math.max(min, Math.min(max, v));
    }
}