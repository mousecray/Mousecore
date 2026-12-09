/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.core.client.gui.dim.layout;

import ru.mousecray.mousecore.api.anno.FieldsAreNonnullByDefault;
import ru.mousecray.mousecore.core.client.gui.dim.GuiVector;

import javax.annotation.Nullable;

@FieldsAreNonnullByDefault
public class GuiLayoutParams {
    public final GuiMargin margin;
    public final AnchorPos anchor;
    public final GuiVector offset;

    public GuiLayoutParams(@Nullable GuiMargin margin, @Nullable AnchorPos anchor, @Nullable GuiVector offset) {
        this.margin = margin != null ? margin : GuiMargin.ZERO();
        this.anchor = anchor != null ? anchor : AnchorPos.TOP_LEFT;
        this.offset = offset != null ? offset : GuiVector.ZERO;
    }
}