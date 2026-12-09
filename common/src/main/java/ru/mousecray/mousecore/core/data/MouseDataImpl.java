/*******************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 ******************************************************************************/

package ru.mousecray.mousecore.core.data;

import ru.mousecray.mousecore.api.anno.MethodReturnsNonnullByDefault;
import ru.mousecray.mousecore.api.data.MouseData;
import ru.mousecray.mousecore.api.data.MouseDataSect;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodReturnsNonnullByDefault
public class MouseDataImpl implements MouseData {
    private final MouseDataSect root;
    private final boolean       threadSafe;

    public MouseDataImpl(boolean threadSafe) {
        this.threadSafe = threadSafe;
        root = new MouseDataSectImpl("", threadSafe);
    }

    public MouseDataImpl(MouseDataSect root, boolean threadSafe) {
        this.threadSafe = threadSafe;
        this.root = root;
    }

    @Override public MouseDataSect getRoot() { return root; }
    @Override public boolean isThreadSafe()  { return threadSafe; }
}