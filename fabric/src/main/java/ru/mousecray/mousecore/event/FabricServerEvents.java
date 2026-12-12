/*******************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 ******************************************************************************/

package ru.mousecray.mousecore.event;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.server.MinecraftServer;
import ru.mousecray.mousecore.core.arch.load.MouseLoadProgress;
import ru.mousecray.mousecore.platform.FabricPlatformHelper;

public class FabricServerEvents {
    public static void registerAll() {
        ServerLifecycleEvents.SERVER_STARTING.register(FabricServerEvents::onServerStarting);
        ServerLifecycleEvents.SERVER_STARTED.register(FabricServerEvents::onServerStarted);
        ServerLifecycleEvents.SERVER_STOPPING.register(FabricServerEvents::onServerStopping);
        ServerLifecycleEvents.SERVER_STOPPED.register(FabricServerEvents::onServerStopped);
    }

    private static void onServerStarting(MinecraftServer server) {
        FabricPlatformHelper.setCurrentServer(server);
    }

    private static void onServerStarted(MinecraftServer server) {
        MouseLoadProgress.finishAllMods();
    }

    private static void onServerStopping(MinecraftServer server) { }

    private static void onServerStopped(MinecraftServer server) {
        FabricPlatformHelper.setCurrentServer(null);
    }
}