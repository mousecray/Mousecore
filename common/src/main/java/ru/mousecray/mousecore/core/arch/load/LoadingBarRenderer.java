package ru.mousecray.mousecore.core.arch.load;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FastColor;

public final class LoadingBarRenderer {
    public static final  int BAR_WIDTH  = 180;
    public static final  int BAR_HEIGHT = 5;
    private static final int PADDING    = 1;

    private LoadingBarRenderer() { }

    public static void drawProgress(GuiGraphics g, int x, int y, String label, float progress, float alpha) {
        int a = Math.round(clamp(alpha) * 255.0F);
        if (a < 4) return;

        Font font = LoadingFont.getFont();

        int textColor = FastColor.ARGB32.color(a, 255, 255, 255);
        int bgColor   = FastColor.ARGB32.color(Math.round(a * 0.55f), 0, 0, 0);
        int fgColor   = FastColor.ARGB32.color(a, 74, 144, 217);

        g.pose().pushPose();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();

        int barY = y + 10;
        g.fill(x, barY, x + BAR_WIDTH, barY + BAR_HEIGHT, bgColor);

        int fillWidth = (int) (BAR_WIDTH * clamp(progress));
        if (fillWidth > 0) {
            g.fill(x + PADDING, barY + PADDING, x + fillWidth - PADDING, barY + BAR_HEIGHT - PADDING, fgColor);
        }

        int textX = x + (BAR_WIDTH - font.width(label)) / 2;
        g.drawString(font, Component.literal(label), textX, y, textColor, false);

        g.flush();
        g.pose().popPose();
    }

    public static void drawActivity(GuiGraphics g, int x, int y, String label, String currentMod, float alpha) {
        int a = Math.round(clamp(alpha) * 255.0F);
        if (a < 4) return;

        Font font = LoadingFont.getFont();

        int textColor = FastColor.ARGB32.color(a, 255, 255, 255);
        int bgColor   = FastColor.ARGB32.color(Math.round(a * 0.55f), 0, 0, 0);
        int fgColor   = FastColor.ARGB32.color(a, 74, 144, 217);

        g.pose().pushPose();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();

        int barY = y + 10;
        g.fill(x, barY, x + BAR_WIDTH, barY + BAR_HEIGHT, bgColor);

        long  time    = System.currentTimeMillis();
        float phase   = (time % 2000L) / 2000f;
        int   segment = 40;
        int   offset  = (int) ((BAR_WIDTH - segment) * Math.abs(1.0f - 2.0f * phase));
        int   segX    = x + offset;
        g.fill(segX, barY + PADDING, segX + segment, barY + BAR_HEIGHT - PADDING, fgColor);

        String text  = (currentMod == null || currentMod.isEmpty()) ? label : label + ": " + currentMod;
        int    textX = x + (BAR_WIDTH - font.width(text)) / 2;
        g.drawString(font, Component.literal(text), textX, y, textColor, false);

        g.flush();
        g.pose().popPose();
    }

    private static float clamp(float v) {
        if (v < 0f) return 0f;
        return Math.min(v, 1f);
    }
}