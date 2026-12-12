/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.ctx.server;

import net.minecraft.server.MinecraftServer;

import java.util.function.Consumer;

public interface MouseServerLifecycleContext {
    void createOnServerStarting(Consumer<MinecraftServer> callback);
    void createOnServerStarted(Consumer<MinecraftServer> callback);
    void createOnServerStopping(Consumer<MinecraftServer> callback);
    void createOnServerStopped(Consumer<MinecraftServer> callback);
}