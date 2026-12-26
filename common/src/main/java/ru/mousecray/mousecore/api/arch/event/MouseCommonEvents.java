/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.event;

import ru.mousecray.mousecore.api.arch.event.entity.*;
import ru.mousecray.mousecore.api.arch.event.entity.living.*;
import ru.mousecray.mousecore.api.arch.event.entity.player.*;
import ru.mousecray.mousecore.api.arch.event.level.MouseLevelLoadEvent;
import ru.mousecray.mousecore.api.arch.event.level.MouseLevelSaveEvent;
import ru.mousecray.mousecore.api.arch.event.level.MouseLevelTickEvent;
import ru.mousecray.mousecore.api.arch.event.level.MouseLevelUnloadEvent;
import ru.mousecray.mousecore.api.arch.event.level.block.*;
import ru.mousecray.mousecore.api.arch.event.level.chunk.MouseChunkLoadEvent;
import ru.mousecray.mousecore.api.arch.event.level.chunk.MouseChunkUnloadEvent;

public interface MouseCommonEvents extends MouseEventListener {
    default void onEntityJoinLevel(MouseEntityJoinLevelEvent event)             { }
    default void onEntityLeaveLevel(MouseEntityLeaveLevelEvent event)           { }
    default void onEntityMount(MouseEntityMountEvent event)                     { }

    default void onLivingAttack(MouseLivingAttackEvent event)                   { }
    default void onLivingHurt(MouseLivingHurtEvent event)                       { }
    default void onLivingDamage(MouseLivingDamageEvent event)                   { }
    default void onLivingAllowDeath(MouseLivingAllowDeathEvent event)           { }
    default void onLivingDeath(MouseLivingDeathEvent event)                     { }
    default void onLivingDrops(MouseLivingDropsEvent event)                     { }
    default void onLivingHeal(MouseLivingHealEvent event)                       { }
    default void onLivingJump(MouseLivingJumpEvent event)                       { }
    default void onLivingFall(MouseLivingFallEvent event)                       { }
    default void onLivingEquipmentChange(MouseLivingEquipmentChangeEvent event) { }
    default void onLivingExperienceDrop(MouseLivingExperienceDropEvent event)   { }

    default void onPlayerDrops(MousePlayerDropsEvent event)                     { }
    default void onPlayerAttackEntity(MousePlayerAttackEntityEvent event)       { }
    default void onPlayerTick(MousePlayerTickEvent event)                       { }
    default void onPlayerInteractBlock(MousePlayerInteractBlockEvent event)     { }
    default void onPlayerInteractItem(MousePlayerInteractItemEvent event)       { }
    default void onPlayerInteractEntity(MousePlayerInteractEntityEvent event)   { }
    default void onPlayerItemPickup(MousePlayerItemPickupEvent event)           { }
    default void onPlayerItemToss(MousePlayerItemTossEvent event)               { }
    default void onPlayerItemCrafted(MousePlayerItemCraftedEvent event)         { }
    default void onPlayerItemSmelted(MousePlayerItemSmeltedEvent event)         { }
    default void onPlayerItemFished(MousePlayerItemFishedEvent event)           { }
    default void onPlayerClone(MousePlayerCloneEvent event)                     { }

    default void onBlockBreak(MouseBlockBreakEvent event)                       { }
    default void onBlockPlace(MouseBlockPlaceEvent event)                       { }
    default void onBlockHarvestDrops(MouseBlockHarvestDropsEvent event)         { }
    default void onCropGrowPre(MouseCropGrowPreEvent event)                     { }
    default void onCropGrowPost(MouseCropGrowPostEvent event)                   { }
    default void onFarmlandTrample(MouseFarmlandTrampleEvent event)             { }

    default void onExplosionStart(MouseExplosionStartEvent event)               { }
    default void onExplosionDetonate(MouseExplosionDetonateEvent event)         { }

    default void onLevelLoad(MouseLevelLoadEvent event)                         { }
    default void onLevelUnload(MouseLevelUnloadEvent event)                     { }
    default void onLevelSave(MouseLevelSaveEvent event)                         { }
    default void onLevelTick(MouseLevelTickEvent event)                         { }

    default void onChunkLoad(MouseChunkLoadEvent event)                         { }
    default void onChunkUnload(MouseChunkUnloadEvent event)                     { }
}