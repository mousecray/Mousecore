/*******************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 ******************************************************************************/

package ru.mousecray.mousecore.event;

import net.fabricmc.fabric.api.event.lifecycle.v1.*;
import net.minecraft.server.MinecraftServer;
import ru.mousecray.mousecore.api.arch.event.MouseEventBus;
import ru.mousecray.mousecore.api.arch.event.entity.MouseEntityJoinLevelEvent;
import ru.mousecray.mousecore.api.arch.event.entity.MouseEntityLeaveLevelEvent;
import ru.mousecray.mousecore.api.arch.event.entity.MouseLivingEquipmentChangeEvent;
import ru.mousecray.mousecore.api.arch.event.entity.player.MousePlayerTickEvent;
import ru.mousecray.mousecore.api.arch.event.level.MouseLevelLoadEvent;
import ru.mousecray.mousecore.api.arch.event.level.MouseLevelTickEvent;
import ru.mousecray.mousecore.api.arch.event.level.MouseLevelUnloadEvent;
import ru.mousecray.mousecore.api.arch.event.level.chunk.MouseChunkLoadEvent;
import ru.mousecray.mousecore.api.arch.event.level.chunk.MouseChunkUnloadEvent;
import ru.mousecray.mousecore.api.arch.event.server.*;
import ru.mousecray.mousecore.core.arch.load.MouseLoadProgress;
import ru.mousecray.mousecore.platform.FabricPlatformHelper;

public class FabricServerEvents {
    public static void registerAll() {
        ServerLifecycleEvents.SERVER_STARTING.register(FabricServerEvents::onServerStarting);
        ServerLifecycleEvents.SERVER_STARTED.register(FabricServerEvents::onServerStarted);
        ServerLifecycleEvents.SERVER_STOPPING.register(FabricServerEvents::onServerStopping);
        ServerLifecycleEvents.SERVER_STOPPED.register(FabricServerEvents::onServerStopped);

        ServerTickEvents.START_SERVER_TICK.register(server -> {
            if (MouseEventBus.hasListeners(MouseServerTickEvent.class)) {
                MouseEventBus.post(new MouseServerTickEvent(server, MousePlayerTickEvent.Phase.START));
            }
        });
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (MouseEventBus.hasListeners(MouseServerTickEvent.class)) {
                MouseEventBus.post(new MouseServerTickEvent(server, MousePlayerTickEvent.Phase.END));
            }
        });

        ServerWorldEvents.LOAD.register((server, world) -> {
            if (MouseEventBus.hasListeners(MouseLevelLoadEvent.class)) {
                MouseEventBus.post(new MouseLevelLoadEvent(world));
            }
        });
        ServerWorldEvents.UNLOAD.register((server, world) -> {
            if (MouseEventBus.hasListeners(MouseLevelUnloadEvent.class)) {
                MouseEventBus.post(new MouseLevelUnloadEvent(world));
            }
        });

        ServerTickEvents.START_WORLD_TICK.register(world -> {
            if (MouseEventBus.hasListeners(MouseLevelTickEvent.class)) {
                MouseEventBus.post(new MouseLevelTickEvent(world, MousePlayerTickEvent.Phase.START));
            }
        });
        ServerTickEvents.END_WORLD_TICK.register(world -> {
            if (MouseEventBus.hasListeners(MouseLevelTickEvent.class)) {
                MouseEventBus.post(new MouseLevelTickEvent(world, MousePlayerTickEvent.Phase.END));
            }
        });

        ServerChunkEvents.CHUNK_LOAD.register((world, chunk) -> {
            if (MouseEventBus.hasListeners(MouseChunkLoadEvent.class)) {
                MouseEventBus.post(new MouseChunkLoadEvent(world, chunk, false));
            }
        });
        ServerChunkEvents.CHUNK_UNLOAD.register((world, chunk) -> {
            if (MouseEventBus.hasListeners(MouseChunkUnloadEvent.class)) {
                MouseEventBus.post(new MouseChunkUnloadEvent(world, chunk));
            }
        });

        ServerEntityEvents.ENTITY_LOAD.register((entity, world) -> {
            if (MouseEventBus.hasListeners(MouseEntityJoinLevelEvent.class)) {
                MouseEventBus.post(new MouseEntityJoinLevelEvent(entity, world, false));
            }
        });
        ServerEntityEvents.ENTITY_UNLOAD.register((entity, world) -> {
            if (MouseEventBus.hasListeners(MouseEntityLeaveLevelEvent.class)) {
                MouseEventBus.post(new MouseEntityLeaveLevelEvent(entity, world));
            }
        });
        ServerEntityEvents.EQUIPMENT_CHANGE.register((livingEntity, equipmentSlot, previousStack, currentStack) -> {
            if (MouseEventBus.hasListeners(MouseLivingEquipmentChangeEvent.class)) {
                MouseEventBus.post(new MouseLivingEquipmentChangeEvent(livingEntity, equipmentSlot, previousStack, currentStack));
            }
        });
    }

    private static void onServerStarting(MinecraftServer server) {
        FabricPlatformHelper.setCurrentServer(server);
        if (MouseEventBus.hasListeners(MouseServerStartingEvent.class)) {
            MouseEventBus.post(new MouseServerStartingEvent(server));
        }
    }

    private static void onServerStarted(MinecraftServer server) {
        MouseLoadProgress.finishAllMods();
        if (MouseEventBus.hasListeners(MouseServerStartedEvent.class)) {
            MouseEventBus.post(new MouseServerStartedEvent(server));
        }
    }

    private static void onServerStopping(MinecraftServer server) {
        if (MouseEventBus.hasListeners(MouseServerStoppingEvent.class)) {
            MouseEventBus.post(new MouseServerStoppingEvent(server));
        }
    }

    private static void onServerStopped(MinecraftServer server) {
        FabricPlatformHelper.setCurrentServer(null);
        if (MouseEventBus.hasListeners(MouseServerStoppedEvent.class)) {
            MouseEventBus.post(new MouseServerStoppedEvent(server));
        }
    }
}