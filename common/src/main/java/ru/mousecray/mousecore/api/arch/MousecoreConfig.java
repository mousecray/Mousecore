/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch;

import ru.mousecray.mousecore.api.config.MouseConfig;
import ru.mousecray.mousecore.api.log.MouseLogger;

public abstract class MousecoreConfig {
    private final MouseConfig internal;
    private final int         version;

    public MousecoreConfig(int version, String modId, String folderName, MouseLogger logger) {
        this.version = version;
        internal = setupStructure(modId, "config/" + folderName, logger);
    }

    protected abstract MouseConfig setupStructure(String modId, String folderName, MouseLogger logger);

    public MouseConfig getInternal() { return internal; }
    public int getConfigVersion()    { return version; }
}