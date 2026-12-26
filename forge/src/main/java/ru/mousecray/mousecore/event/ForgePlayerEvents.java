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
import net.minecraftforge.event.entity.living.*;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.EntityItemPickupEvent;
import net.minecraftforge.event.entity.player.PlayerDropsEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import ru.mousecray.mousecore.api.arch.event.MouseEventBus;
import ru.mousecray.mousecore.api.arch.event.entity.living.*;
import ru.mousecray.mousecore.api.arch.event.entity.player.*;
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

        if (MouseEventBus.hasListeners(MousePlayerCloneEvent.class)) {
            MouseEventBus.post(new MousePlayerCloneEvent(event.getOriginal(), event.getEntity(), event.isWasDeath()));
        }
    }

    @SubscribeEvent
    public void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            MouseAnchors.syncAll(player);
            if (MouseEventBus.hasListeners(MousePlayerLoggedInEvent.class)) {
                MouseEventBus.post(new MousePlayerLoggedInEvent(player));
            }
        }
    }

    @SubscribeEvent
    public void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && MouseEventBus.hasListeners(MousePlayerLoggedOutEvent.class)) {
            MouseEventBus.post(new MousePlayerLoggedOutEvent(player));
        }
    }

    @SubscribeEvent
    public void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            MouseAnchors.syncAll(player);
            if (MouseEventBus.hasListeners(MousePlayerRespawnEvent.class)) {
                MouseEventBus.post(new MousePlayerRespawnEvent(player, event.isEndConquered()));
            }
        }
    }

    @SubscribeEvent
    public void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            MouseAnchors.syncAll(player);
            if (MouseEventBus.hasListeners(MousePlayerChangedDimensionEvent.class)) {
                MouseEventBus.post(new MousePlayerChangedDimensionEvent(player, event.getFrom(), event.getTo()));
            }
        }
    }

    @SubscribeEvent
    public void onStartTracking(PlayerEvent.StartTracking event) {
        if (event.getEntity() instanceof ServerPlayer player) MouseAnchors.syncAll(event.getTarget(), player);
    }

    @SubscribeEvent
    public void onLivingDeath(LivingDeathEvent event) {
        if (MouseEventBus.hasListeners(MouseLivingAllowDeathEvent.class)) {
            MouseLivingAllowDeathEvent allowEvent = MouseEventBus.post(
                    new MouseLivingAllowDeathEvent(event.getEntity(), event.getSource())
            );
            if (allowEvent.isCanceled()) {
                event.setCanceled(true);
                return;
            }
        }
        if (MouseEventBus.hasListeners(MouseLivingDeathEvent.class)) {
            MouseEventBus.post(new MouseLivingDeathEvent(event.getEntity(), event.getSource()));
        }
    }

    @SubscribeEvent
    public void onLivingDrops(LivingDropsEvent event) {
        if (event.getEntity() instanceof Player) return;
        if (!MouseEventBus.hasListeners(MouseLivingDropsEvent.class)) return;
        MouseLivingDropsEvent custom = MouseEventBus.post(new MouseLivingDropsEvent(
                event.getEntity(),
                event.getSource(),
                event.getDrops(),
                event.getLootingLevel(),
                event.isRecentlyHit()
        ));
        if (custom.isCanceled()) event.setCanceled(true);
    }

    @SubscribeEvent
    public void onPlayerDrops(PlayerDropsEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        if (!MouseEventBus.hasListeners(MousePlayerDropsEvent.class)) return;
        MousePlayerDropsEvent custom = MouseEventBus.post(new MousePlayerDropsEvent(
                player,
                event.getSource(),
                event.getDrops(),
                event.getLootingLevel(),
                event.isRecentlyHit()
        ));
        if (custom.isCanceled()) event.setCanceled(true);
    }

    @SubscribeEvent
    public void onLivingHurt(LivingHurtEvent event) {
        if (!MouseEventBus.hasListeners(MouseLivingHurtEvent.class)) return;
        MouseLivingHurtEvent custom = MouseEventBus.post(new MouseLivingHurtEvent(
                event.getEntity(),
                event.getSource(),
                event.getAmount()
        ));
        if (custom.isCanceled()) event.setCanceled(true);
        else event.setAmount(custom.getAmount());
    }

    @SubscribeEvent
    public void onLivingHeal(LivingHealEvent event) {
        if (!MouseEventBus.hasListeners(MouseLivingHealEvent.class)) return;
        MouseLivingHealEvent custom = MouseEventBus.post(new MouseLivingHealEvent(event.getEntity(), event.getAmount()));
        if (custom.isCanceled()) event.setCanceled(true);
        else event.setAmount(custom.getAmount());
    }

    @SubscribeEvent
    public void onLivingJump(LivingEvent.LivingJumpEvent event) {
        if (MouseEventBus.hasListeners(MouseLivingJumpEvent.class)) {
            MouseEventBus.post(new MouseLivingJumpEvent(event.getEntity()));
        }
    }

    @SubscribeEvent
    public void onLivingFall(LivingFallEvent event) {
        if (!MouseEventBus.hasListeners(MouseLivingFallEvent.class)) return;
        MouseLivingFallEvent custom = MouseEventBus.post(new MouseLivingFallEvent(
                event.getEntity(),
                event.getDistance(),
                event.getDamageMultiplier()
        ));
        if (custom.isCanceled()) {
            event.setCanceled(true);
        } else {
            event.setDistance(custom.getDistance());
            event.setDamageMultiplier(custom.getDamageMultiplier());
        }
    }

    @SubscribeEvent
    public void onItemToss(ItemTossEvent event) {
        if (!MouseEventBus.hasListeners(MousePlayerItemTossEvent.class)) return;
        MousePlayerItemTossEvent custom = MouseEventBus.post(new MousePlayerItemTossEvent(
                event.getPlayer(),
                event.getEntity()
        ));
        if (custom.isCanceled()) event.setCanceled(true);
    }

    @SubscribeEvent
    public void onItemPickup(EntityItemPickupEvent event) {
        if (!MouseEventBus.hasListeners(MousePlayerItemPickupEvent.class)) return;
        MousePlayerItemPickupEvent custom = MouseEventBus.post(new MousePlayerItemPickupEvent(
                event.getEntity(),
                event.getItem(),
                event.getItem().getItem()
        ));
        if (custom.isCanceled()) event.setCanceled(true);
    }

    @SubscribeEvent
    public void onPlayerAttack(AttackEntityEvent event) {
        if (!MouseEventBus.hasListeners(MousePlayerAttackEntityEvent.class)) return;
        MousePlayerAttackEntityEvent custom = MouseEventBus.post(new MousePlayerAttackEntityEvent(
                event.getEntity(),
                event.getTarget()
        ));
        if (custom.isCanceled()) event.setCanceled(true);
    }

    @SubscribeEvent
    public void onItemCrafted(PlayerEvent.ItemCraftedEvent event) {
        if (MouseEventBus.hasListeners(MousePlayerItemCraftedEvent.class)) {
            MouseEventBus.post(new MousePlayerItemCraftedEvent(
                    event.getEntity(),
                    event.getCrafting(),
                    event.getInventory()
            ));
        }
    }

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (!MouseEventBus.hasListeners(MousePlayerTickEvent.class)) return;
        MousePlayerTickEvent.Phase phase = event.phase == TickEvent.Phase.START
                ? MousePlayerTickEvent.Phase.START
                : MousePlayerTickEvent.Phase.END;
        MouseEventBus.post(new MousePlayerTickEvent(event.player, phase));
    }
}