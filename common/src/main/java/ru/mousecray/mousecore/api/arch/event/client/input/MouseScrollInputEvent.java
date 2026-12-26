/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.event.client.input;

import ru.mousecray.mousecore.api.arch.event.MouseEvent;
import ru.mousecray.mousecore.api.utils.MouseSide;

public class MouseScrollInputEvent extends MouseEvent {
    private final double  scrollDelta;
    private final double  mouseX;
    private final double  mouseY;
    private final boolean leftDown;
    private final boolean middleDown;
    private final boolean rightDown;

    public MouseScrollInputEvent(double scrollDelta, boolean leftDown, boolean middleDown, boolean rightDown, double mouseX, double mouseY) {
        this.scrollDelta = scrollDelta;
        this.leftDown = leftDown;
        this.middleDown = middleDown;
        this.rightDown = rightDown;
        this.mouseX = mouseX;
        this.mouseY = mouseY;
    }

    @Override public MouseSide getSide()    { return MouseSide.CLIENT; }

    @Override public boolean isCancelable() { return true; }

    public double getScrollDelta()          { return scrollDelta; }
    public double getMouseX()               { return mouseX; }
    public double getMouseY()               { return mouseY; }
    public boolean isLeftDown()             { return leftDown; }
    public boolean isMiddleDown()           { return middleDown; }
    public boolean isRightDown()            { return rightDown; }
}