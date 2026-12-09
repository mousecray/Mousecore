/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.core.client.gui.event;

import ru.mousecray.mousecore.core.client.gui.MGuiElement;

public class GuiSliderChangedEvent<T extends MGuiElement<T>> extends GuiEvent<T> {
    private int oldValue;
    private int newValue;

    void setOldValue(int oldValue) { this.oldValue = oldValue; }
    void setNewValue(int newValue) { this.newValue = newValue; }

    public int getOldValue()       { return oldValue; }
    public int getNewValue()       { return newValue; }
}