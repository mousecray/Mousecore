/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.event.client.screen;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;

public class MouseContainerScreenRenderFgEvent extends MouseScreenEvent {
    private final GuiGraphics guiGraphics;
    private final int         mouseX;
    private final int         mouseY;

    public MouseContainerScreenRenderFgEvent(AbstractContainerScreen<?> screen, GuiGraphics guiGraphics, int mouseX, int mouseY) {
        super(screen);
        this.guiGraphics = guiGraphics;
        this.mouseX = mouseX;
        this.mouseY = mouseY;
    }

    @Override public AbstractContainerScreen<?> getScreen() { return (AbstractContainerScreen<?>) super.getScreen(); }

    public GuiGraphics getGuiGraphics()                     { return guiGraphics; }
    public int getMouseX()                                  { return mouseX; }
    public int getMouseY()                                  { return mouseY; }
}