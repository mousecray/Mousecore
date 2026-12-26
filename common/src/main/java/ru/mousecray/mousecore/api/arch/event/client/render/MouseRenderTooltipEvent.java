/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.event.client.render;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;
import ru.mousecray.mousecore.api.arch.event.MouseEvent;
import ru.mousecray.mousecore.api.utils.MouseSide;

public class MouseRenderTooltipEvent extends MouseEvent {
    private final ItemStack   itemStack;
    private final GuiGraphics guiGraphics;
    private final Font        font;
    private       int         x;
    private       int         y;

    public MouseRenderTooltipEvent(ItemStack itemStack, GuiGraphics guiGraphics, int x, int y, Font font) {
        this.itemStack = itemStack;
        this.guiGraphics = guiGraphics;
        this.x = x;
        this.y = y;
        this.font = font;
    }

    @Override public MouseSide getSide()    { return MouseSide.CLIENT; }

    @Override public boolean isCancelable() { return true; }

    public ItemStack getItemStack()         { return itemStack; }
    public GuiGraphics getGuiGraphics()     { return guiGraphics; }
    public Font getFont()                   { return font; }
    public int getX()                       { return x; }
    public void setX(int x)                 { this.x = x; }
    public int getY()                       { return y; }
    public void setY(int y)                 { this.y = y; }
}