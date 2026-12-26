/*******************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 ******************************************************************************/

package ru.mousecray.mousecore;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import ru.mousecray.mousecore.api.anno.SkipAutoLoad;
import ru.mousecray.mousecore.api.arch.MousecoreMod;
import ru.mousecray.mousecore.api.log.ConsoleColor;
import ru.mousecray.mousecore.api.log.LogPrefixes;
import ru.mousecray.mousecore.api.log.MouseLogger;
import ru.mousecray.mousecore.arch.ctx.server.FabricCommandContext;
import ru.mousecray.mousecore.arch.ctx.server.FabricServerLifecycleContext;
import ru.mousecray.mousecore.arch.module.FabricModuleClassGuard;
import ru.mousecray.mousecore.core.Mousecore;
import ru.mousecray.mousecore.core.arch.content.MouseTabManager;
import ru.mousecray.mousecore.core.arch.load.MouseLoadProgress;
import ru.mousecray.mousecore.event.FabricClientEvents;
import ru.mousecray.mousecore.event.FabricPlayerEvents;
import ru.mousecray.mousecore.event.FabricServerEvents;
import ru.mousecray.mousecore.platform.FabricPlatformHelper;

import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Stream;

public class MousecoreFabric implements ModInitializer, ClientModInitializer {
    private static Mousecore mousecore;

    @Override
    public void onInitialize() {
        mousecore = Mousecore.getInstance();

        mousecore.getLogger().atInfo()
                .withPrefix(LogPrefixes.INIT)
                .withStyle(ConsoleColor.GREEN_BG)
                .log("Initialize Fabric library");

        FabricModuleClassGuard.install();

        FabricPlayerEvents.registerAll();
        FabricServerEvents.registerAll();

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            for (FabricCommandContext ctx : FabricCommandContext.all()) ctx.flush(dispatcher, registryAccess);
        });

        ServerLifecycleEvents.SERVER_STARTING.register(server -> {
            for (var cb : FabricServerLifecycleContext.ALL_STARTING) cb.accept(server);
        });
        ServerLifecycleEvents.SERVER_STARTED.register(server -> {
            for (var cb : FabricServerLifecycleContext.ALL_STARTED) cb.accept(server);
        });
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
            for (var cb : FabricServerLifecycleContext.ALL_STOPPING) cb.accept(server);
        });
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            for (var cb : FabricServerLifecycleContext.ALL_STOPPED) cb.accept(server);
        });

        mousecore.registerBuiltinContent();

        var discovered = discoverMods(mousecore.getLogger());
        mousecore.instantiateAll(discovered, mousecore.getLogger());

        MouseTabManager.finalizeTabs();
    }

    public static Mousecore getMousecore() { return mousecore; }

    @Override
    public void onInitializeClient() {
        FabricClientEvents.registerAll();
        FabricPlatformHelper.flushClientInitTasks();
        ModelLoadingPlugin.register(ctx -> mousecore.collect(ctx::addModels, ctx::addModels));
        ClientLifecycleEvents.CLIENT_STARTED.register(client -> MouseLoadProgress.finishAllMods());
    }

    private static Set<Class<?>> discoverMods(MouseLogger logger) {
        Set<Class<?>> result = new HashSet<>();
        ClassLoader   cl     = Thread.currentThread().getContextClassLoader();

        for (ModContainer mod : FabricLoader.getInstance().getAllMods()) for (Path root : mod.getRootPaths()) scanRoot(root, result, cl, logger);
        return result;
    }

    private static void scanRoot(Path root, Set<Class<?>> result, ClassLoader cl, MouseLogger logger) {
        if (!Files.exists(root)) return;

        try (Stream<Path> stream = Files.walk(root)) {
            stream.filter(p -> p.toString().endsWith(".class"))
                    .forEach(p -> {
                        try {
                            Path   relative = root.relativize(p);
                            String pathStr  = relative.toString().replace('\\', '/');
                            if (pathStr.startsWith("/")) pathStr = pathStr.substring(1);

                            String binaryName = pathStr.substring(0, pathStr.length() - 6).replace('/', '.');

                            Class<?> clazz = Class.forName(binaryName, false, cl);

                            if (Modifier.isAbstract(clazz.getModifiers())) return;
                            if (clazz.isAnnotationPresent(SkipAutoLoad.class)) return;
                            if (!MousecoreMod.class.isAssignableFrom(clazz)) return;

                            result.add(clazz);
                        } catch (Throwable ignored) { }
                    });
        } catch (Exception e) {
            logger.atError()
                    .withPrefix(LogPrefixes.INIT)
                    .log("Failed to scan root path {0}", root);
        }
    }
}