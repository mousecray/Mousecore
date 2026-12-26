/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.event.client.render;

import net.minecraft.client.gui.GuiGraphics;
import ru.mousecray.mousecore.api.arch.event.MouseEvent;
import ru.mousecray.mousecore.api.arch.event.client.input.MouseButtonInputEvent;
import ru.mousecray.mousecore.api.utils.MouseSide;

public class MouseRenderGuiEvent extends MouseEvent {
    private final MouseButtonInputEvent.Phase phase;
    private final GuiGraphics                 guiGraphics;
    private final float                       partialTick;

    public MouseRenderGuiEvent(MouseButtonInputEvent.Phase phase, GuiGraphics guiGraphics, float partialTick) {
        this.phase = phase;
        this.guiGraphics = guiGraphics;
        this.partialTick = partialTick;
    }

    @Override public MouseSide getSide()          { return MouseSide.CLIENT; }

    @Override public boolean isCancelable()       { return phase == MouseButtonInputEvent.Phase.PRE; }

    public MouseButtonInputEvent.Phase getPhase() { return phase; }
    public GuiGraphics getGuiGraphics()           { return guiGraphics; }
    public float getPartialTick()                 { return partialTick; }
}