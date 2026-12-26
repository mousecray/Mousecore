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
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.event.entity.EntityMountEvent;
import net.minecraftforge.event.entity.item.ItemTossEvent;
import net.minecraftforge.event.entity.living.*;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.EntityItemPickupEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import ru.mousecray.mousecore.api.arch.event.MouseEventBus;
import ru.mousecray.mousecore.api.arch.event.MouseEventResult;
import ru.mousecray.mousecore.api.arch.event.entity.*;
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
    public void onEntityJoinLevel(EntityJoinLevelEvent event) {
        if (!MouseEventBus.hasListeners(MouseEntityJoinLevelEvent.class)) return;
        MouseEntityJoinLevelEvent custom = MouseEventBus.post(new MouseEntityJoinLevelEvent(
                event.getEntity(),
                event.getLevel(),
                event.loadedFromDisk()
        ));
        if (custom.isCanceled()) event.setCanceled(true);
    }

    @SubscribeEvent
    public void onEntityLeaveLevel(EntityLeaveLevelEvent event) {
        if (MouseEventBus.hasListeners(MouseEntityLeaveLevelEvent.class)) {
            MouseEventBus.post(new MouseEntityLeaveLevelEvent(event.getEntity(), event.getLevel()));
        }
    }

    @SubscribeEvent
    public void onEntityMount(EntityMountEvent event) {
        if (!MouseEventBus.hasListeners(MouseEntityMountEvent.class)) return;
        MouseEntityMountEvent custom = MouseEventBus.post(new MouseEntityMountEvent(
                event.getEntityMounting(),
                event.getEntityBeingMounted(),
                event.getLevel(),
                event.isMounting()
        ));
        if (custom.isCanceled()) event.setCanceled(true);
    }

    @SubscribeEvent
    public void onLivingAttack(LivingAttackEvent event) {
        if (!MouseEventBus.hasListeners(MouseLivingAttackEvent.class)) return;
        MouseLivingAttackEvent custom = MouseEventBus.post(new MouseLivingAttackEvent(
                event.getEntity(),
                event.getSource(),
                event.getAmount()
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
    public void onLivingDamage(LivingDamageEvent event) {
        if (!MouseEventBus.hasListeners(MouseLivingDamageEvent.class)) return;
        MouseLivingDamageEvent custom = MouseEventBus.post(new MouseLivingDamageEvent(
                event.getEntity(),
                event.getSource(),
                event.getAmount()
        ));
        if (custom.isCanceled()) event.setCanceled(true);
        else event.setAmount(custom.getAmount());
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
        if (event.getEntity() instanceof Player player) {
            if (!MouseEventBus.hasListeners(MousePlayerDropsEvent.class)) return;
            MousePlayerDropsEvent custom = MouseEventBus.post(new MousePlayerDropsEvent(
                    player,
                    event.getSource(),
                    event.getDrops(),
                    event.getLootingLevel(),
                    event.isRecentlyHit()
            ));
            if (custom.isCanceled()) event.setCanceled(true);
            return;
        }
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
    public void onLivingEquipmentChange(LivingEquipmentChangeEvent event) {
        if (MouseEventBus.hasListeners(MouseLivingEquipmentChangeEvent.class)) {
            MouseEventBus.post(new MouseLivingEquipmentChangeEvent(
                    event.getEntity(),
                    event.getSlot(),
                    event.getFrom(),
                    event.getTo()
            ));
        }
    }

    @SubscribeEvent
    public void onLivingExperienceDrop(LivingExperienceDropEvent event) {
        if (!MouseEventBus.hasListeners(MouseLivingExperienceDropEvent.class)) return;
        MouseLivingExperienceDropEvent custom = MouseEventBus.post(new MouseLivingExperienceDropEvent(
                event.getEntity(),
                event.getAttackingPlayer(),
                event.getDroppedExperience()
        ));
        if (custom.isCanceled()) event.setCanceled(true);
        else event.setDroppedExperience(custom.getDroppedExperience());
    }

    @SubscribeEvent
    public void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (!MouseEventBus.hasListeners(MousePlayerInteractBlockEvent.class)) return;
        MousePlayerInteractBlockEvent custom = MouseEventBus.post(new MousePlayerInteractBlockEvent(
                event.getEntity(),
                event.getHand(),
                event.getPos(),
                event.getFace(),
                event.getHitVec(),
                MousePlayerInteractBlockEvent.Action.RIGHT_CLICK
        ));
        if (custom.isCanceled()) {
            event.setCanceled(true);
            event.setCancellationResult(custom.getCancellationResult());
        } else {
            if (custom.getUseBlock() != MouseEventResult.DEFAULT) event.setUseBlock(toForgeResult(custom.getUseBlock()));
            if (custom.getUseItem() != MouseEventResult.DEFAULT) event.setUseItem(toForgeResult(custom.getUseItem()));
        }
    }

    @SubscribeEvent
    public void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
        if (!MouseEventBus.hasListeners(MousePlayerInteractBlockEvent.class)) return;
        MousePlayerInteractBlockEvent custom = MouseEventBus.post(new MousePlayerInteractBlockEvent(
                event.getEntity(),
                event.getHand(),
                event.getPos(),
                event.getFace(),
                null,
                MousePlayerInteractBlockEvent.Action.LEFT_CLICK
        ));
        if (custom.isCanceled()) {
            event.setCanceled(true);
            event.setCancellationResult(custom.getCancellationResult());
        } else {
            if (custom.getUseBlock() != MouseEventResult.DEFAULT) event.setUseBlock(toForgeResult(custom.getUseBlock()));
            if (custom.getUseItem() != MouseEventResult.DEFAULT) event.setUseItem(toForgeResult(custom.getUseItem()));
        }
    }

    @SubscribeEvent
    public void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        if (!MouseEventBus.hasListeners(MousePlayerInteractItemEvent.class)) return;
        MousePlayerInteractItemEvent custom = MouseEventBus.post(new MousePlayerInteractItemEvent(
                event.getEntity(),
                event.getHand(),
                event.getItemStack()
        ));
        if (custom.isCanceled()) {
            event.setCanceled(true);
            event.setCancellationResult(custom.getCancellationResult());
        }
    }

    @SubscribeEvent
    public void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        if (!MouseEventBus.hasListeners(MousePlayerInteractEntityEvent.class)) return;
        MousePlayerInteractEntityEvent custom = MouseEventBus.post(new MousePlayerInteractEntityEvent(
                event.getEntity(),
                event.getHand(),
                event.getTarget()
        ));
        if (custom.isCanceled()) {
            event.setCanceled(true);
            event.setCancellationResult(custom.getCancellationResult());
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
    public void onItemSmelted(PlayerEvent.ItemSmeltedEvent event) {
        if (MouseEventBus.hasListeners(MousePlayerItemSmeltedEvent.class)) {
            MouseEventBus.post(new MousePlayerItemSmeltedEvent(
                    event.getEntity(),
                    event.getSmelting()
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

    private static Event.Result toForgeResult(MouseEventResult result) {
        return switch (result) {
            case ALLOW -> Event.Result.ALLOW;
            case DENY -> Event.Result.DENY;
            case DEFAULT -> Event.Result.DEFAULT;
        };
    }
}