/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.event.client.screen;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import ru.mousecray.mousecore.api.arch.event.client.input.MouseButtonInputEvent;

public class MouseScreenRenderEvent extends MouseScreenEvent {
    private final MouseButtonInputEvent.Phase phase;
    private final GuiGraphics                 guiGraphics;
    private final int                         mouseX;
    private final int                         mouseY;
    private final float                       partialTick;

    public MouseScreenRenderEvent(Screen screen, MouseButtonInputEvent.Phase phase, GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super(screen);
        this.phase = phase;
        this.guiGraphics = guiGraphics;
        this.mouseX = mouseX;
        this.mouseY = mouseY;
        this.partialTick = partialTick;
    }

    @Override public boolean isCancelable()       { return phase == MouseButtonInputEvent.Phase.PRE; }

    public MouseButtonInputEvent.Phase getPhase() { return phase; }
    public GuiGraphics getGuiGraphics()           { return guiGraphics; }
    public int getMouseX()                        { return mouseX; }
    public int getMouseY()                        { return mouseY; }
    public float getPartialTick()                 { return partialTick; }
}