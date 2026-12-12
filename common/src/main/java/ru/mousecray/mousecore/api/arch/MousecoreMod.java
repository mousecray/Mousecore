/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch;

import org.apache.logging.log4j.LogManager;
import ru.mousecray.mousecore.api.arch.proxy.MouseCommonProxy;
import ru.mousecray.mousecore.api.log.ConsoleColor;
import ru.mousecray.mousecore.api.log.MouseLogger;
import ru.mousecray.mousecore.api.platform.PlatformHelper;
import ru.mousecray.mousecore.api.utils.MouseStaticData;

import java.util.HashMap;
import java.util.Map;

public abstract class MousecoreMod<T extends MousecoreConfig> {
    private static final Map<String, MousecoreMod> INSTANCES = new HashMap<>();

    private final   MouseLogger      logger;
    private final   String           modId;
    protected final MouseCommonProxy proxy;
    private final   T                config;

    protected MousecoreMod(String modId) {
        this.modId = modId;
        proxy = PlatformHelper.getInstance().isClientSide()
                ? createClientProxy()
                : createServerProxy();
        INSTANCES.put(modId, this);

        logger = new MouseLogger(LogManager.getLogger(MouseStaticData.MOUSECORE_MOD_ID), "[${value}]", ConsoleColor.BLUE);
        config = createConfig();
    }

    protected abstract MouseCommonProxy createClientProxy();
    protected abstract MouseCommonProxy createServerProxy();
    protected abstract T createConfig();

    public MouseCommonProxy getProxy()           { return proxy; }
    public String getModId()                     { return modId; }
    public static MousecoreMod get(String modId) { return INSTANCES.get(modId); }
    public MouseLogger getLogger()               { return logger; }
    public T getConfig()                         { return config; }
}