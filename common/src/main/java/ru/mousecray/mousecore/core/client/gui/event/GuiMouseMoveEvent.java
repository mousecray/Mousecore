/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.core.client.gui.event;

import ru.mousecray.mousecore.core.client.gui.MGuiElement;
import ru.mousecray.mousecore.core.client.gui.misc.MoveDirection;

import javax.annotation.Nullable;

public class GuiMouseMoveEvent<T extends MGuiElement<T>> extends GuiMouseEvent<T> {
    @Nullable private MoveDirection moveDirection;

    void setMoveDirection(@Nullable MoveDirection moveDirection) { this.moveDirection = moveDirection; }
    @Nullable public MoveDirection getMoveDirection()            { return moveDirection; }
}