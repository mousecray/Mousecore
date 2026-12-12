/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.arch.ctx.server;

import net.minecraft.server.MinecraftServer;
import ru.mousecray.mousecore.api.arch.ctx.server.MouseServerLifecycleContext;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

public final class ForgeServerLifecycleContext implements MouseServerLifecycleContext {

    public static final List<Consumer<MinecraftServer>> ALL_STARTING = new CopyOnWriteArrayList<>();
    public static final List<Consumer<MinecraftServer>> ALL_STARTED  = new CopyOnWriteArrayList<>();
    public static final List<Consumer<MinecraftServer>> ALL_STOPPING = new CopyOnWriteArrayList<>();
    public static final List<Consumer<MinecraftServer>> ALL_STOPPED  = new CopyOnWriteArrayList<>();

    public ForgeServerLifecycleContext(String modId)                           { }

    @Override public void createOnServerStarting(Consumer<MinecraftServer> cb) { ALL_STARTING.add(cb); }
    @Override public void createOnServerStarted(Consumer<MinecraftServer> cb)  { ALL_STARTED.add(cb); }
    @Override public void createOnServerStopping(Consumer<MinecraftServer> cb) { ALL_STOPPING.add(cb); }
    @Override public void createOnServerStopped(Consumer<MinecraftServer> cb)  { ALL_STOPPED.add(cb); }
}