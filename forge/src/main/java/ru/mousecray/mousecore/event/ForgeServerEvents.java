/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.event;

import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.level.ChunkEvent;
import net.minecraftforge.event.level.ExplosionEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import ru.mousecray.mousecore.api.arch.event.MouseEventBus;
import ru.mousecray.mousecore.api.arch.event.MouseEventResult;
import ru.mousecray.mousecore.api.arch.event.entity.player.MousePlayerTickEvent;
import ru.mousecray.mousecore.api.arch.event.level.*;
import ru.mousecray.mousecore.api.arch.event.level.block.*;
import ru.mousecray.mousecore.api.arch.event.level.chunk.MouseChunkLoadEvent;
import ru.mousecray.mousecore.api.arch.event.level.chunk.MouseChunkUnloadEvent;
import ru.mousecray.mousecore.api.arch.event.server.*;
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
        if (MouseEventBus.hasListeners(MouseServerStartingEvent.class)) {
            MouseEventBus.post(new MouseServerStartingEvent(event.getServer()));
        }
    }

    @SubscribeEvent
    public void onServerStarted(ServerStartedEvent event) {
        for (var cb : ForgeServerLifecycleContext.ALL_STARTED) cb.accept(event.getServer());
        if (MouseEventBus.hasListeners(MouseServerStartedEvent.class)) {
            MouseEventBus.post(new MouseServerStartedEvent(event.getServer()));
        }
    }

    @SubscribeEvent
    public void onServerStopping(ServerStoppingEvent event) {
        for (var cb : ForgeServerLifecycleContext.ALL_STOPPING) cb.accept(event.getServer());
        if (MouseEventBus.hasListeners(MouseServerStoppingEvent.class)) {
            MouseEventBus.post(new MouseServerStoppingEvent(event.getServer()));
        }
    }

    @SubscribeEvent
    public void onServerStopped(ServerStoppedEvent event) {
        for (var cb : ForgeServerLifecycleContext.ALL_STOPPED) cb.accept(event.getServer());
        if (MouseEventBus.hasListeners(MouseServerStoppedEvent.class)) {
            MouseEventBus.post(new MouseServerStoppedEvent(event.getServer()));
        }
    }

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (!MouseEventBus.hasListeners(MouseServerTickEvent.class)) return;
        MousePlayerTickEvent.Phase phase = event.phase == TickEvent.Phase.START
                ? MousePlayerTickEvent.Phase.START
                : MousePlayerTickEvent.Phase.END;
        MouseEventBus.post(new MouseServerTickEvent(event.getServer(), phase));
    }

    @SubscribeEvent
    public void onLevelLoad(LevelEvent.Load event) {
        if (MouseEventBus.hasListeners(MouseLevelLoadEvent.class)) {
            MouseEventBus.post(new MouseLevelLoadEvent(event.getLevel()));
        }
    }

    @SubscribeEvent
    public void onLevelUnload(LevelEvent.Unload event) {
        if (MouseEventBus.hasListeners(MouseLevelUnloadEvent.class)) {
            MouseEventBus.post(new MouseLevelUnloadEvent(event.getLevel()));
        }
    }

    @SubscribeEvent
    public void onLevelSave(LevelEvent.Save event) {
        if (MouseEventBus.hasListeners(MouseLevelSaveEvent.class)) {
            MouseEventBus.post(new MouseLevelSaveEvent(event.getLevel()));
        }
    }

    @SubscribeEvent
    public void onLevelTick(TickEvent.LevelTickEvent event) {
        if (!MouseEventBus.hasListeners(MouseLevelTickEvent.class)) return;
        MousePlayerTickEvent.Phase phase = event.phase == TickEvent.Phase.START
                ? MousePlayerTickEvent.Phase.START
                : MousePlayerTickEvent.Phase.END;
        MouseEventBus.post(new MouseLevelTickEvent(event.level, phase));
    }

    @SubscribeEvent
    public void onChunkLoad(ChunkEvent.Load event) {
        if (MouseEventBus.hasListeners(MouseChunkLoadEvent.class)) {
            MouseEventBus.post(new MouseChunkLoadEvent(event.getLevel(), event.getChunk(), event.isNewChunk()));
        }
    }

    @SubscribeEvent
    public void onChunkUnload(ChunkEvent.Unload event) {
        if (MouseEventBus.hasListeners(MouseChunkUnloadEvent.class)) {
            MouseEventBus.post(new MouseChunkUnloadEvent(event.getLevel(), event.getChunk()));
        }
    }

    @SubscribeEvent
    public void onBlockBreak(BlockEvent.BreakEvent event) {
        if (!MouseEventBus.hasListeners(MouseBlockBreakEvent.class)) return;
        MouseBlockBreakEvent custom = MouseEventBus.post(new MouseBlockBreakEvent(
                event.getLevel(),
                event.getPos(),
                event.getState(),
                event.getPlayer(),
                event.getExpToDrop()
        ));
        if (custom.isCanceled()) event.setCanceled(true);
        else event.setExpToDrop(custom.getExpToDrop());
    }

    @SubscribeEvent
    public void onBlockPlace(BlockEvent.EntityPlaceEvent event) {
        if (!MouseEventBus.hasListeners(MouseBlockPlaceEvent.class)) return;
        MouseBlockPlaceEvent custom = MouseEventBus.post(new MouseBlockPlaceEvent(
                event.getLevel(),
                event.getPos(),
                event.getPlacedBlock(),
                event.getPlacedAgainst(),
                event.getEntity()
        ));
        if (custom.isCanceled()) event.setCanceled(true);
    }

    @SubscribeEvent
    public void onCropGrowPre(BlockEvent.CropGrowEvent.Pre event) {
        if (!MouseEventBus.hasListeners(MouseCropGrowPreEvent.class)) return;
        MouseCropGrowPreEvent custom = MouseEventBus.post(new MouseCropGrowPreEvent(
                event.getLevel(),
                event.getPos(),
                event.getState()
        ));
        if (custom.getOutcome() == MouseEventResult.ALLOW) event.setResult(Event.Result.ALLOW);
        else if (custom.getOutcome() == MouseEventResult.DENY) event.setResult(Event.Result.DENY);
    }

    @SubscribeEvent
    public void onCropGrowPost(BlockEvent.CropGrowEvent.Post event) {
        if (MouseEventBus.hasListeners(MouseCropGrowPostEvent.class)) {
            MouseEventBus.post(new MouseCropGrowPostEvent(
                    event.getLevel(),
                    event.getPos(),
                    event.getOriginalState(),
                    event.getState()
            ));
        }
    }

    @SubscribeEvent
    public void onFarmlandTrample(BlockEvent.FarmlandTrampleEvent event) {
        if (!MouseEventBus.hasListeners(MouseFarmlandTrampleEvent.class)) return;
        MouseFarmlandTrampleEvent custom = MouseEventBus.post(new MouseFarmlandTrampleEvent(
                event.getLevel(),
                event.getPos(),
                event.getState(),
                event.getEntity(),
                event.getFallDistance()
        ));
        if (custom.isCanceled()) event.setCanceled(true);
    }

    @SubscribeEvent
    public void onExplosionStart(ExplosionEvent.Start event) {
        if (!MouseEventBus.hasListeners(MouseExplosionStartEvent.class)) return;
        MouseExplosionStartEvent custom = MouseEventBus.post(new MouseExplosionStartEvent(
                event.getLevel(),
                event.getExplosion()
        ));
        if (custom.isCanceled()) event.setCanceled(true);
    }

    @SubscribeEvent
    public void onExplosionDetonate(ExplosionEvent.Detonate event) {
        if (MouseEventBus.hasListeners(MouseExplosionDetonateEvent.class)) {
            MouseEventBus.post(new MouseExplosionDetonateEvent(
                    event.getLevel(),
                    event.getExplosion(),
                    event.getAffectedEntities(),
                    event.getAffectedBlocks()
            ));
        }
    }
}