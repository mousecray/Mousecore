/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.core.client.gui.misc.cache;

import ru.mousecray.mousecore.api.anno.MethodReturnsNonnullByDefault;
import ru.mousecray.mousecore.core.client.gui.MGuiElement;
import ru.mousecray.mousecore.core.client.gui.container.MGuiGridPanel;
import ru.mousecray.mousecore.core.client.gui.dim.GuiVector;
import ru.mousecray.mousecore.core.client.gui.dim.layout.AnchorPos;
import ru.mousecray.mousecore.core.client.gui.dim.layout.GridPos;
import ru.mousecray.mousecore.core.client.gui.dim.layout.GuiMargin;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.Objects;

@ParametersAreNonnullByDefault
@MethodReturnsNonnullByDefault
public class GuiGridCacheBuilder<T extends MGuiElement<?>, D extends MGuiGridPanel> extends GuiCacheBuilder<T, D, GuiGridCacheBuilder<T, D>> {
    private GridPos gridPos = GridPos.DEFAULT();

    public GuiGridCacheBuilder<T, D> setGridPos(GridPos gridPos) {
        this.gridPos = Objects.requireNonNull(gridPos);
        return this;
    }

    @Override
    protected void setObjToParent(D parent, T obj, GuiMargin margin, AnchorPos anchor, GuiVector offset) {
        parent.addChild(obj, margin, anchor, offset, gridPos);
    }
}