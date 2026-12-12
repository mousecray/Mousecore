/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.core.arch.load;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

public final class LoadingBarRenderer {
    private static final int BAR_WIDTH  = 180;
    private static final int BAR_HEIGHT = 8;
    private static final int PADDING    = 2;
    private static final int TEXT_COLOR = 0xFFFFFF;
    private static final int BG_COLOR   = 0x80000000;
    private static final int FG_COLOR   = 0xFF4A90D9;

    private LoadingBarRenderer() { }

    public static void drawProgress(GuiGraphics g, int x, int y, String label, float progress) {
        g.drawString(net.minecraft.client.Minecraft.getInstance().font,
                Component.literal(label), x, y, TEXT_COLOR, false);

        int barY = y + 10;
        g.fill(x, barY, x + BAR_WIDTH, barY + BAR_HEIGHT, BG_COLOR);

        int fillWidth = (int) (BAR_WIDTH * clamp(progress));
        if (fillWidth > 0) {
            g.fill(x + PADDING, barY + PADDING, x + fillWidth - PADDING, barY + BAR_HEIGHT - PADDING, FG_COLOR);
        }
    }

    public static void drawActivity(GuiGraphics g, int x, int y, String label, String currentMod) {
        String text = currentMod == null || currentMod.isEmpty() ? label : label + ": " + currentMod;
        g.drawString(net.minecraft.client.Minecraft.getInstance().font,
                Component.literal(text), x, y, TEXT_COLOR, false);

        int barY = y + 10;
        g.fill(x, barY, x + BAR_WIDTH, barY + BAR_HEIGHT, BG_COLOR);

        long  time    = System.currentTimeMillis();
        float phase   = (time % 2000L) / 2000f;
        int   segment = 40;
        int   offset  = (int) ((BAR_WIDTH - segment) * Math.abs(1.0f - 2.0f * phase));
        int   segX    = x + offset;
        g.fill(segX, barY + PADDING, segX + segment, barY + BAR_HEIGHT - PADDING, FG_COLOR);
    }

    private static float clamp(float v) { return v < 0f ? 0f : Math.min(v, 1f); }
}