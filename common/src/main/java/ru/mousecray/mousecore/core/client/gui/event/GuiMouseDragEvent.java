/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.core.client.gui.event;

import ru.mousecray.mousecore.core.client.gui.MGuiElement;

public class GuiMouseDragEvent<T extends MGuiElement<T>> extends GuiMouseMoveEvent<T> {
    private int diffX, diffY;
    private int tickDown;

    void setDiffX(int diffX)       { this.diffX = diffX; }
    void setDiffY(int diffY)       { this.diffY = diffY; }
    void setTickDown(int tickDown) { this.tickDown = tickDown; }

    public int getDiffX()          { return diffX; }
    public int getDiffY()          { return diffY; }
    public int getTickDown()       { return tickDown; }
}