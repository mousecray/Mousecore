/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.core.client.gui.control;

import ru.mousecray.mousecore.core.client.gui.MGuiLabel;
import ru.mousecray.mousecore.core.client.gui.component.lang.MGuiString;
import ru.mousecray.mousecore.core.client.gui.dim.GuiShape;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
public class MGuiSimpleLabel extends MGuiLabel<MGuiSimpleLabel> {
    public MGuiSimpleLabel(MGuiString text, GuiShape shape) {
        super(shape);
        setGuiString(text);
    }
}