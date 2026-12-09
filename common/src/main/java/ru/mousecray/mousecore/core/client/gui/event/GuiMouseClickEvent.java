/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.core.client.gui.event;

import ru.mousecray.mousecore.api.anno.MethodReturnsNonnullByDefault;
import ru.mousecray.mousecore.core.client.gui.MGuiElement;
import ru.mousecray.mousecore.core.client.gui.misc.ClickType;

@MethodReturnsNonnullByDefault
public class GuiMouseClickEvent<T extends MGuiElement<T>> extends GuiMouseEvent<T> {
    private final ClickType clickType;

    public GuiMouseClickEvent(ClickType clickType) { this.clickType = clickType; }
    public ClickType getClickType()                { return clickType; }
}