/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch;

import ru.mousecray.mousecore.api.VoidConsumer;
import ru.mousecray.mousecore.api.config.MouseConfig;
import ru.mousecray.mousecore.api.log.MouseLogger;

import javax.annotation.Nullable;

public abstract class MousecoreConfig {
    private final MouseConfig  internal;
    private final int          version;
    private final VoidConsumer lastAction;

    public MousecoreConfig(int version, String modId, String folderName, MouseLogger logger) {
        this(version, modId, folderName, logger, null);
    }

    public MousecoreConfig(int version, String modId, String folderName, MouseLogger logger, @Nullable VoidConsumer lastAction) {
        this.version = version;
        this.lastAction = lastAction;
        internal = setupStructure(modId, "config/" + folderName, logger);

        internal.load();
        internal.save(false).waitResult();

        if (lastAction != null) lastAction.accept();
    }

    protected abstract MouseConfig setupStructure(String modId, String folderName, MouseLogger logger);

    public MouseConfig getInternal() { return internal; }
    public int getConfigVersion()    { return version; }
}