/*******************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 ******************************************************************************/

package ru.mousecray.mousecore.event;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.item.ItemTossEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.EntityItemPickupEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import ru.mousecray.mousecore.api.minecraft.achor.MouseAnchors;
import ru.mousecray.mousecore.core.arch.event.MouseEvents;

@SuppressWarnings("resource")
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

    @SubscribeEvent
    public void onLivingDeath(LivingDeathEvent event) {
        if (MouseEvents.fireLivingAllowDeath(event.getEntity(), event.getSource())) {
            event.setCanceled(true);
            return;
        }
        MouseEvents.fireLivingDeath(event.getEntity(), event.getSource());
    }

    @SubscribeEvent
    public void onLivingDrops(LivingDropsEvent event) {
        if (event.getEntity() instanceof Player) return;
        MouseEvents.fireLivingDrops(event.getEntity(), event.getSource(), event.getDrops());
    }

    @SubscribeEvent
    public void onPlayerDrops(PlayerDropsEvent event) {
        if (event.getEntity() instanceof Player player) {
            MouseEvents.firePlayerDrops(player, event.getSource(), event.getDrops());
        }
    }

    @SubscribeEvent
    public void onItemToss(ItemTossEvent event) {
        MouseEvents.fireItemToss(event.getPlayer(), event.getEntity());
    }

    @SubscribeEvent
    public void onItemPickup(EntityItemPickupEvent event) {
        if (MouseEvents.fireItemPickup(event.getEntity(), event.getItem())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onPlayerAttack(AttackEntityEvent event) {
        if (MouseEvents.firePlayerAttack(event.getEntity(), event.getTarget())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onLivingHurt(LivingHurtEvent event) {
        if (MouseEvents.fireLivingHurt(event.getEntity(), event.getSource(), event.getAmount())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onItemCrafted(PlayerEvent.ItemCraftedEvent event) {
        MouseEvents.fireItemCrafted(event.getEntity(), event.getCrafting());
    }

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.END && !event.player.level().isClientSide()) {
            MouseEvents.firePlayerTick(event.player);
        }
    }
}