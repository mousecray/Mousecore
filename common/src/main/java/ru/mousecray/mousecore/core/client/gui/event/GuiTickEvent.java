/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.core.client.gui.event;

import net.minecraft.client.gui.GuiGraphics;
import ru.mousecray.mousecore.core.client.gui.MGuiElement;

import javax.annotation.Nullable;

public class GuiTickEvent<T extends MGuiElement<T>> extends GuiEvent<T> {
    private           float       partialTick;
    @Nullable private GuiGraphics guiGraphics;

    void setPartialTick(float partialTick)                 { this.partialTick = partialTick; }
    public float getPartialTick()                          { return partialTick; }

    void setGuiGraphics(@Nullable GuiGraphics guiGraphics) { this.guiGraphics = guiGraphics; }
    @Nullable public GuiGraphics getGuiGraphics()          { return guiGraphics; }

    @Override
    protected void reset() {
        super.reset();
        guiGraphics = null;
    }
}