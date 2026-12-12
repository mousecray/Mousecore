/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.event;

import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import ru.mousecray.mousecore.arch.ctx.server.ForgeCommandContext;
import ru.mousecray.mousecore.arch.ctx.server.ForgeServerLifecycleContext;

public final class ForgeServerEvents {
    @SubscribeEvent
    public void onRegisterCommands(RegisterCommandsEvent event) {
        for (ForgeCommandContext ctx : ForgeCommandContext.all()) {
            ctx.flush(event.getDispatcher(), event.getBuildContext());
        }
    }

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
        for (var cb : ForgeServerLifecycleContext.ALL_STARTING) cb.accept(event.getServer());
    }

    @SubscribeEvent
    public void onServerStarted(ServerStartedEvent event) {
        for (var cb : ForgeServerLifecycleContext.ALL_STARTED) cb.accept(event.getServer());
    }

    @SubscribeEvent
    public void onServerStopping(ServerStoppingEvent event) {
        for (var cb : ForgeServerLifecycleContext.ALL_STOPPING) cb.accept(event.getServer());
    }

    @SubscribeEvent
    public void onServerStopped(ServerStoppedEvent event) {
        for (var cb : ForgeServerLifecycleContext.ALL_STOPPED) cb.accept(event.getServer());
    }
}