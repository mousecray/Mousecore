/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.event;

import ru.mousecray.mousecore.api.arch.event.entity.living.*;
import ru.mousecray.mousecore.api.arch.event.entity.player.*;
import ru.mousecray.mousecore.api.arch.event.level.block.MouseBlockHarvestDropsEvent;

public interface MouseCommonEvents extends MouseEventListener {
    default void onLivingAllowDeath(MouseLivingAllowDeathEvent event)     { }
    default void onLivingDeath(MouseLivingDeathEvent event)               { }
    default void onLivingDrops(MouseLivingDropsEvent event)               { }
    default void onLivingHurt(MouseLivingHurtEvent event)                 { }
    default void onLivingHeal(MouseLivingHealEvent event)                 { }
    default void onLivingJump(MouseLivingJumpEvent event)                 { }
    default void onLivingFall(MouseLivingFallEvent event)                 { }

    default void onPlayerDrops(MousePlayerDropsEvent event)               { }
    default void onPlayerAttackEntity(MousePlayerAttackEntityEvent event) { }
    default void onPlayerTick(MousePlayerTickEvent event)                 { }
    default void onPlayerItemPickup(MousePlayerItemPickupEvent event)     { }
    default void onPlayerItemToss(MousePlayerItemTossEvent event)         { }
    default void onPlayerItemCrafted(MousePlayerItemCraftedEvent event)   { }
    default void onPlayerItemFished(MousePlayerItemFishedEvent event)     { }
    default void onPlayerClone(MousePlayerCloneEvent event)               { }

    default void onBlockHarvestDrops(MouseBlockHarvestDropsEvent event)   { }
}