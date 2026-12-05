/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.event;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.server.MinecraftServer;
import ru.mousecray.mousecore.platform.FabricPlatformHelper;

public class ServerEvents {
    public static void registerAll() {
        ServerLifecycleEvents.SERVER_STARTING.register(ServerEvents::onServerStart);
        ServerLifecycleEvents.SERVER_STOPPED.register(ServerEvents::onServerStop);
    }

    private static void onServerStop(MinecraftServer server) {
        FabricPlatformHelper.setCurrentServer(server);
    }

    private static void onServerStart(MinecraftServer minecraftServer) {
        FabricPlatformHelper.setCurrentServer(null);
    }
}