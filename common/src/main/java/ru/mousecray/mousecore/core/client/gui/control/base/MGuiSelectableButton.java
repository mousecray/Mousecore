/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.core.client.gui.control.base;

import ru.mousecray.mousecore.core.client.gui.component.lang.MGuiString;
import ru.mousecray.mousecore.core.client.gui.dim.GuiShape;
import ru.mousecray.mousecore.core.client.gui.event.GuiMouseClickEvent;

import javax.annotation.ParametersAreNonnullByDefault;

import static ru.mousecray.mousecore.core.client.gui.component.state.MGuiElementState.SELECTED;

@ParametersAreNonnullByDefault
public abstract class MGuiSelectableButton<T extends MGuiSelectableButton<T>> extends MGuiBaseButton<T> {
    public MGuiSelectableButton(GuiShape shape, MGuiString text) {
        super(shape, text);
    }

    @Override
    public void onClick(GuiMouseClickEvent<T> event) {
        if (getStateManager().has(SELECTED)) getStateManager().remove(SELECTED);
        else getStateManager().add(SELECTED);
        super.onClick(event);
    }
}