/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.event;

import ru.mousecray.mousecore.api.utils.MouseSide;

public abstract class MouseEvent {
    private boolean canceled;

    public boolean isCancelable()     { return false; }
    public MouseSide getSide()        { return MouseSide.BOTH; }
    
    public final boolean isCanceled() { return canceled; }

    public final void setCanceled(boolean canceled) {
        if (canceled && !isCancelable()) throw new UnsupportedOperationException("Event is not cancelable: " + getClass().getName());
        this.canceled = canceled;
    }
}