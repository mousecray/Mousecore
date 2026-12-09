/*******************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 ******************************************************************************/

package ru.mousecray.mousecore.api.data.io;

import ru.mousecray.mousecore.api.anno.MethodReturnsNonnullByDefault;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodReturnsNonnullByDefault
public record MouseDataOptions(boolean useGzip, boolean useStringPool) {
    public static final MouseDataOptions DEFAULT    = new MouseDataOptions(false, true);
    public static final MouseDataOptions COMPRESSED = new MouseDataOptions(true, true);
    public static final MouseDataOptions RAW        = new MouseDataOptions(false, false);

    public MouseDataOptions withGzip(boolean gzip)       { return new MouseDataOptions(gzip, useStringPool); }
    public MouseDataOptions withStringPool(boolean pool) { return new MouseDataOptions(useGzip, pool); }
}