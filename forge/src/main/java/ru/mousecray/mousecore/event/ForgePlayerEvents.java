/*******************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 ******************************************************************************/

package ru.mousecray.mousecore.event;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import ru.mousecray.mousecore.api.minecraft.achor.MouseAnchors;

public final class ForgePlayerEvents {
    @SubscribeEvent
    public void onPlayerClone(PlayerEvent.Clone event) {
        MouseAnchors.flush(event.getOriginal());

        CompoundTag oldRoot = event.getOriginal().getPersistentData();
        if (oldRoot.contains(Player.PERSISTED_NBT_TAG, Tag.TAG_COMPOUND)) {
            CompoundTag oldPersisted = oldRoot.getCompound(Player.PERSISTED_NBT_TAG);
            if (!oldPersisted.isEmpty()) {
                CompoundTag newRoot = event.getEntity().getPersistentData();
                if (!newRoot.contains(Player.PERSISTED_NBT_TAG, Tag.TAG_COMPOUND)) {
                    newRoot.put(Player.PERSISTED_NBT_TAG, oldPersisted.copy());
                }
            }
        }

        MouseAnchors.onPlayerClone(event.getOriginal(), event.getEntity(), event.isWasDeath());
    }

    @SubscribeEvent
    public void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) MouseAnchors.syncAll(player);
    }

    @SubscribeEvent
    public void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) MouseAnchors.syncAll(player);
    }

    @SubscribeEvent
    public void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) MouseAnchors.syncAll(player);
    }

    @SubscribeEvent
    public void onStartTracking(PlayerEvent.StartTracking event) {
        if (event.getEntity() instanceof ServerPlayer player) MouseAnchors.syncAll(event.getTarget(), player);
    }
}