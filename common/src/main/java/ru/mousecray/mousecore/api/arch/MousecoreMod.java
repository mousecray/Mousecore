/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch;

import org.apache.logging.log4j.LogManager;
import ru.mousecray.mousecore.api.arch.ctx.client.MouseParticleContext;
import ru.mousecray.mousecore.api.arch.ctx.client.MouseRendererContext;
import ru.mousecray.mousecore.api.arch.ctx.client.MouseScreenContext;
import ru.mousecray.mousecore.api.arch.ctx.common.MouseBlockContext;
import ru.mousecray.mousecore.api.arch.ctx.common.MouseEntityContext;
import ru.mousecray.mousecore.api.arch.ctx.common.MouseItemContext;
import ru.mousecray.mousecore.api.arch.ctx.common.MousePacketContext;
import ru.mousecray.mousecore.api.arch.ctx.server.MouseCommandContext;
import ru.mousecray.mousecore.api.arch.ctx.server.MouseServerLifecycleContext;
import ru.mousecray.mousecore.api.arch.loader.client.MouseParticleLoader;
import ru.mousecray.mousecore.api.arch.loader.client.MouseRendererLoader;
import ru.mousecray.mousecore.api.arch.loader.client.MouseScreenLoader;
import ru.mousecray.mousecore.api.arch.loader.common.MouseBlockLoader;
import ru.mousecray.mousecore.api.arch.loader.common.MouseEntityLoader;
import ru.mousecray.mousecore.api.arch.loader.common.MouseItemLoader;
import ru.mousecray.mousecore.api.arch.loader.common.MousePacketLoader;
import ru.mousecray.mousecore.api.arch.loader.server.MouseCommandLoader;
import ru.mousecray.mousecore.api.arch.loader.server.MouseServerLifecycleLoader;
import ru.mousecray.mousecore.api.arch.proxy.MouseProxy;
import ru.mousecray.mousecore.api.log.ConsoleColor;
import ru.mousecray.mousecore.api.log.MouseLogger;
import ru.mousecray.mousecore.api.platform.PlatformHelper;
import ru.mousecray.mousecore.core.arch.load.MouseAutoRegister;
import ru.mousecray.mousecore.core.arch.load.MouseLoadProgress;
import ru.mousecray.mousecore.core.log.Log4jFileColorFilter;

import java.util.HashMap;
import java.util.Map;

public abstract class MousecoreMod<T extends MousecoreConfig> {
    private static final Map<String, MousecoreMod> INSTANCES = new HashMap<>();

    private final   MouseLogger logger;
    private final   String      modId;
    protected final MouseProxy  proxy;
    private final   T           config;

    protected MousecoreMod(String modId) {
        this.modId = modId;
        MouseLoadProgress.setCurrentMod(modId);

        Log4jFileColorFilter.install();

        INSTANCES.put(modId, this);

        logger = new MouseLogger(LogManager.getLogger(modId), "[${value}]", ConsoleColor.BLUE);
        config = createConfig();

        proxy = createProxy();

        PlatformHelper ph         = PlatformHelper.getInstance();
        boolean        clientSide = ph.isClientSide();

        MouseBlockLoader blockLoader = proxy.createBlockLoader();
        if (blockLoader != null) {
            MouseBlockContext ctx = ph.createBlockContext(modId);
            blockLoader.create(ctx);
            MouseAutoRegister.blocks(ctx, blockLoader);
        }

        MouseItemLoader itemLoader = proxy.createItemLoader();
        if (itemLoader != null) {
            MouseItemContext ctx = ph.createItemContext(modId);
            itemLoader.create(ctx);
            MouseAutoRegister.items(ctx, itemLoader);
        }

        MouseEntityLoader entityLoader = proxy.createEntityLoader();
        if (entityLoader != null) {
            MouseEntityContext ctx = ph.createEntityContext(modId);
            entityLoader.create(ctx);
            MouseAutoRegister.entities(ctx, entityLoader);
        }

        MousePacketLoader packetLoader = proxy.createPacketLoader();
        if (packetLoader != null) {
            MousePacketContext ctx = ph.createPacketContext(modId);
            packetLoader.create(ctx);
        }


        if (clientSide) {
            MouseRendererLoader rendererLoader = proxy.createRendererLoader();
            if (rendererLoader != null) {
                MouseRendererContext ctx = ph.createRendererContext(modId);
                rendererLoader.create(ctx);
            }

            MouseScreenLoader screenLoader = proxy.createScreenLoader();
            if (screenLoader != null) {
                MouseScreenContext ctx = ph.createScreenContext(modId);
                screenLoader.create(ctx);
            }

            MouseParticleLoader particleLoader = proxy.createParticleLoader();
            if (particleLoader != null) {
                MouseParticleContext ctx = ph.createParticleContext(modId);
                particleLoader.create(ctx);
            }
        }

        MouseCommandLoader commandLoader = proxy.createCommandLoader();
        if (commandLoader != null) {
            MouseCommandContext ctx = ph.createCommandContext(modId);
            commandLoader.create(ctx);
        }

        MouseServerLifecycleLoader lifecycleLoader = proxy.createServerLifecycleLoader();
        if (lifecycleLoader != null) {
            MouseServerLifecycleContext ctx = ph.createServerLifecycleContext(modId);
            lifecycleLoader.create(ctx);
        }

        MouseLoadProgress.markModDone(modId);
    }

    protected abstract MouseProxy createProxy();
    protected abstract T createConfig();

    public MouseProxy getProxy()                 { return proxy; }
    public String getModId()                     { return modId; }
    public static MousecoreMod get(String modId) { return INSTANCES.get(modId); }
    public MouseLogger getLogger()               { return logger; }
    public T getConfig()                         { return config; }

    public static boolean hasInstance(Class<?> clazz) {
        for (MousecoreMod<?> instance : INSTANCES.values()) if (instance.getClass() == clazz) return true;
        return false;
    }
}