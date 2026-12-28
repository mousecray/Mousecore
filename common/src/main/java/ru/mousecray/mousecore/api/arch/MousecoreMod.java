/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch;

import org.apache.logging.log4j.LogManager;
import ru.mousecray.mousecore.api.arch.module.MouseModule;
import ru.mousecray.mousecore.api.arch.module.MouseModuleManager;
import ru.mousecray.mousecore.api.arch.proxy.MouseProxy;
import ru.mousecray.mousecore.api.log.ConsoleColor;
import ru.mousecray.mousecore.api.log.MouseLogger;
import ru.mousecray.mousecore.api.platform.PlatformHelper;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

public abstract class MousecoreMod<T extends MousecoreConfig> {
    private static final     Map<String, MousecoreMod<?>> INSTANCES = new HashMap<>();
    @Nullable private static Consumer<String>             loadStartHook;
    @Nullable private static Consumer<String>             loadDoneHook;

    private final           MouseLogger        logger;
    private final           String             modId;
    protected final         MouseProxy         proxy;
    private final           T                  config;
    @Nullable private final MouseModuleManager moduleManager;

    public static void setLoadHooks(@Nullable Consumer<String> startHook, @Nullable Consumer<String> doneHook) {
        loadStartHook = startHook;
        loadDoneHook = doneHook;
    }

    protected MousecoreMod(String modId) {
        this.modId = modId;
        if (loadStartHook != null) loadStartHook.accept(modId);

        INSTANCES.put(modId, this);

        logger = new MouseLogger(LogManager.getLogger(modId), "[${value}]", ConsoleColor.BLUE);
        config = createConfig();
        config.initialize(modId, logger);

        moduleManager = createModuleManager();
        if (moduleManager != null) moduleManager.initialize(modId);

        proxy = createProxy();

        PlatformHelper ph = PlatformHelper.getInstance();

        ph.registerBlocks(modId, proxy::createBlockLoader);
        ph.registerItems(modId, proxy::createItemLoader);
        ph.registerEntities(modId, proxy::createEntityLoader);
        ph.registerSounds(modId, proxy::createSoundLoader);
        ph.registerEffects(modId, proxy::createEffectLoader);
        ph.registerCreativeTabs(modId, proxy::createCreativeTabLoader);
        ph.registerMenus(modId, proxy::createMenuLoader);
        ph.registerDamageTypes(modId, proxy::createDamageLoader);
        ph.registerTriggers(modId, proxy::createTriggerLoader);
        ph.registerPackets(modId, proxy::createPacketLoader);
        ph.registerEvents(modId, proxy::createEventLoader);

        if (ph.isClientSide()) {
            ph.registerRenderers(modId, proxy::createRendererLoader);
            ph.registerScreens(modId, proxy::createScreenLoader);
            ph.registerParticles(modId, proxy::createParticleLoader);
        }

        ph.registerCommands(modId, proxy::createCommandLoader);
        ph.registerServerLifecycle(modId, proxy::createServerLifecycleLoader);

        if (moduleManager != null) {
            for (MouseModule module : moduleManager.getActiveModules()) {
                MouseProxy moduleProxy = module.getProxy();
                if (moduleProxy != null) {
                    ph.registerBlocks(modId, moduleProxy::createBlockLoader);
                    ph.registerItems(modId, moduleProxy::createItemLoader);
                    ph.registerEntities(modId, moduleProxy::createEntityLoader);
                    ph.registerSounds(modId, moduleProxy::createSoundLoader);
                    ph.registerEffects(modId, moduleProxy::createEffectLoader);
                    ph.registerCreativeTabs(modId, moduleProxy::createCreativeTabLoader);
                    ph.registerMenus(modId, moduleProxy::createMenuLoader);
                    ph.registerDamageTypes(modId, moduleProxy::createDamageLoader);
                    ph.registerTriggers(modId, moduleProxy::createTriggerLoader);
                    ph.registerPackets(modId, moduleProxy::createPacketLoader);
                    ph.registerEvents(modId, moduleProxy::createEventLoader);

                    if (ph.isClientSide()) {
                        ph.registerRenderers(modId, moduleProxy::createRendererLoader);
                        ph.registerScreens(modId, moduleProxy::createScreenLoader);
                        ph.registerParticles(modId, moduleProxy::createParticleLoader);
                    }

                    ph.registerCommands(modId, moduleProxy::createCommandLoader);
                    ph.registerServerLifecycle(modId, moduleProxy::createServerLifecycleLoader);
                }
            }
        }

        if (loadDoneHook != null) loadDoneHook.accept(modId);
    }

    @Nullable protected abstract MouseModuleManager createModuleManager();

    protected abstract MouseProxy createProxy();
    protected abstract T createConfig();

    @Nullable public MouseModuleManager getModuleManager() { return moduleManager; }
    public MouseProxy getProxy()                           { return proxy; }
    public String getModId()                               { return modId; }
    public static MousecoreMod<?> get(String modId)        { return INSTANCES.get(modId); }
    public MouseLogger getLogger()                         { return logger; }
    public T getConfig()                                   { return config; }

    public static boolean hasInstance(Class<?> clazz) {
        for (MousecoreMod<?> instance : INSTANCES.values()) if (instance.getClass() == clazz) return true;
        return false;
    }
}