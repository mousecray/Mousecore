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
    private                 MouseConfig  internal;
    private final           int          version;
    private final           String       folderName;
    @Nullable private final VoidConsumer lastAction;
    private                 String       modId;
    private                 MouseLogger  logger;

    public MousecoreConfig(int version, String folderName) { this(version, folderName, null); }

    public MousecoreConfig(int version, String folderName, @Nullable VoidConsumer lastAction) {
        this.version = version;
        this.folderName = folderName;
        this.lastAction = lastAction;
    }

    protected abstract MouseConfig setupStructure(String modid, String folderName, MouseLogger logger);

    public void initialize(String modId, MouseLogger logger) {
        this.modId = modId;
        this.logger = logger;
        internal = setupStructure(modId, "config/" + folderName, logger);

        internal.load();
        internal.save(false).waitResult();

        if (lastAction != null) lastAction.accept();
    }

    public String getModId()         { return modId; }
    public MouseLogger getLogger()   { return logger; }
    public MouseConfig getInternal() { return internal; }
    public int getConfigVersion()    { return version; }
}