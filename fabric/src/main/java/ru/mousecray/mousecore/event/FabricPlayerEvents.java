/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.event;

import net.fabricmc.fabric.api.entity.event.v1.ServerEntityWorldChangeEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.networking.v1.EntityTrackingEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import ru.mousecray.mousecore.api.arch.event.MouseEventBus;
import ru.mousecray.mousecore.api.arch.event.entity.living.MouseLivingAllowDeathEvent;
import ru.mousecray.mousecore.api.arch.event.entity.living.MouseLivingDeathEvent;
import ru.mousecray.mousecore.api.arch.event.entity.player.*;
import ru.mousecray.mousecore.api.minecraft.achor.MouseAnchors;
import ru.mousecray.mousecore.nbt.PersistentDataHolder;

import javax.annotation.Nullable;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

public class FabricPlayerEvents {
    private static final ThreadLocal<Deque<List<ItemEntity>>> DEATH_DROP_CAPTURE =
            ThreadLocal.withInitial(ArrayDeque::new);

    public static void registerAll() {
        ServerPlayerEvents.COPY_FROM.register(FabricPlayerEvents::onPlayerCopy);
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayer player = handler.getPlayer();
            MouseAnchors.syncAll(player);
            if (MouseEventBus.hasListeners(MousePlayerLoggedInEvent.class)) {
                MouseEventBus.post(new MousePlayerLoggedInEvent(player));
            }
        });
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            if (MouseEventBus.hasListeners(MousePlayerLoggedOutEvent.class)) {
                MouseEventBus.post(new MousePlayerLoggedOutEvent(handler.getPlayer()));
            }
        });
        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> {
            MouseAnchors.syncAll(newPlayer);
            if (MouseEventBus.hasListeners(MousePlayerRespawnEvent.class)) {
                MouseEventBus.post(new MousePlayerRespawnEvent(newPlayer, alive));
            }
        });
        ServerEntityWorldChangeEvents.AFTER_PLAYER_CHANGE_WORLD.register((player, origin, destination) -> {
            MouseAnchors.syncAll(player);
            if (MouseEventBus.hasListeners(MousePlayerChangedDimensionEvent.class)) {
                MouseEventBus.post(new MousePlayerChangedDimensionEvent(player, origin.dimension(), destination.dimension()));
            }
        });
        EntityTrackingEvents.START_TRACKING.register(MouseAnchors::syncAll);

        ServerLivingEntityEvents.ALLOW_DEATH.register((entity, source, amount) -> {
            if (!MouseEventBus.hasListeners(MouseLivingAllowDeathEvent.class)) return true;
            return !MouseEventBus.post(new MouseLivingAllowDeathEvent(entity, source)).isCanceled();
        });
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
            if (MouseEventBus.hasListeners(MouseLivingDeathEvent.class)) {
                MouseEventBus.post(new MouseLivingDeathEvent(entity, source));
            }
        });
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (!world.isClientSide() && MouseEventBus.hasListeners(MousePlayerAttackEntityEvent.class)) {
                if (MouseEventBus.post(new MousePlayerAttackEntityEvent(player, entity)).isCanceled()) {
                    return InteractionResult.FAIL;
                }
            }
            return InteractionResult.PASS;
        });
    }

    public static void pushDropCapture() {
        DEATH_DROP_CAPTURE.get().push(new ArrayList<>());
    }

    public static boolean tryCaptureDrop(ItemEntity itemEntity) {
        Deque<List<ItemEntity>> stack = DEATH_DROP_CAPTURE.get();
        if (stack.isEmpty()) return false;
        stack.peek().add(itemEntity);
        return true;
    }

    @Nullable
    public static List<ItemEntity> popDropCapture() {
        Deque<List<ItemEntity>> stack = DEATH_DROP_CAPTURE.get();
        return stack.isEmpty() ? null : stack.pop();
    }

    private static void onPlayerCopy(ServerPlayer oldPlayer, ServerPlayer newPlayer, boolean alive) {
        MouseAnchors.flush(oldPlayer);

        CompoundTag oldData = ((PersistentDataHolder) oldPlayer).mousecore$getPersistentDataOrNull();
        if (oldData != null && !oldData.isEmpty()) ((PersistentDataHolder) newPlayer).mousecore$getOrCreatePersistentData().merge(oldData.copy());

        MouseAnchors.onPlayerClone(oldPlayer, newPlayer, !alive);

        if (MouseEventBus.hasListeners(MousePlayerCloneEvent.class)) {
            MouseEventBus.post(new MousePlayerCloneEvent(oldPlayer, newPlayer, !alive));
        }
    }
}