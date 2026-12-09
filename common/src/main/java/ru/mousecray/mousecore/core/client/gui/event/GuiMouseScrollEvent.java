/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.core.client.gui.event;

import ru.mousecray.mousecore.core.client.gui.MGuiElement;
import ru.mousecray.mousecore.core.client.gui.misc.ScrollDirection;

import javax.annotation.Nullable;

public class GuiMouseScrollEvent<T extends MGuiElement<T>> extends GuiMouseEvent<T> {
    @Nullable private ScrollDirection scrollDirection;
    private           int             scrollAmount;

    void setScrollDirection(@Nullable ScrollDirection scrollDirection) { this.scrollDirection = scrollDirection; }
    @Nullable public ScrollDirection getScrollDirection()              { return scrollDirection; }

    void setScrollAmount(int scrollAmount)                             { this.scrollAmount = scrollAmount; }
    public int getScrollAmount()                                       { return scrollAmount; }
}