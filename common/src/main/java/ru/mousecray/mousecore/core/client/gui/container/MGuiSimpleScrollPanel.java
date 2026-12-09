/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.core.client.gui.container;

import ru.mousecray.mousecore.core.client.gui.MGuiScrollPanel;
import ru.mousecray.mousecore.core.client.gui.dim.GuiShape;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
public class MGuiSimpleScrollPanel extends MGuiScrollPanel<MGuiSimpleScrollPanel> {
    public MGuiSimpleScrollPanel(GuiShape shape) { super(shape); }
}