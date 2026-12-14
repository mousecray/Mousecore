/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch;

import org.apache.logging.log4j.LogManager;
import ru.mousecray.mousecore.api.arch.module.MouseModule;
import ru.mousecray.mousecore.api.arch.proxy.MouseProxy;
import ru.mousecray.mousecore.api.log.ConsoleColor;
import ru.mousecray.mousecore.api.log.MouseLogger;
import ru.mousecray.mousecore.api.platform.PlatformHelper;
import ru.mousecray.mousecore.core.arch.load.MouseLoadProgress;
import ru.mousecray.mousecore.core.arch.module.MouseModuleManager;
import ru.mousecray.mousecore.core.log.Log4jFileColorFilter;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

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

        registerModules(this::addModule);
        MouseModuleManager.initializeModules(modId);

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
        ph.registerPackets(modId, proxy::createPacketLoader);

        if (ph.isClientSide()) {
            ph.registerRenderers(modId, proxy::createRendererLoader);
            ph.registerScreens(modId, proxy::createScreenLoader);
            ph.registerParticles(modId, proxy::createParticleLoader);
        }

        ph.registerCommands(modId, proxy::createCommandLoader);
        ph.registerServerLifecycle(modId, proxy::createServerLifecycleLoader);

        List<MouseModule> activeModules = MouseModuleManager.getActiveModules(modId);
        for (MouseModule module : activeModules) {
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
                ph.registerPackets(modId, moduleProxy::createPacketLoader);

                if (ph.isClientSide()) {
                    ph.registerRenderers(modId, moduleProxy::createRendererLoader);
                    ph.registerScreens(modId, moduleProxy::createScreenLoader);
                    ph.registerParticles(modId, moduleProxy::createParticleLoader);
                }

                ph.registerCommands(modId, moduleProxy::createCommandLoader);
                ph.registerServerLifecycle(modId, moduleProxy::createServerLifecycleLoader);
            }
        }

        MouseLoadProgress.markModDone(modId);
    }

    protected void registerModules(Consumer<MouseModule> registry) { }

    protected void addModule(MouseModule module) {
        MouseModuleManager.register(modId, module);
    }

    public <M extends MouseModule> M getModule(String moduleId) {
        return MouseModuleManager.getModule(modId, moduleId);
    }

    public boolean isModuleActive(String moduleId) {
        return MouseModuleManager.isModuleActive(modId, moduleId);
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