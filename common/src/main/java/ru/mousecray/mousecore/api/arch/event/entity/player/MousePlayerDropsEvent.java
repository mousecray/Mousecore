/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.event.entity.player;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import ru.mousecray.mousecore.api.arch.event.entity.living.MouseLivingDropsEvent;

import java.util.Collection;

public class MousePlayerDropsEvent extends MouseLivingDropsEvent {
    public MousePlayerDropsEvent(Player player, DamageSource source, Collection<ItemEntity> drops, int lootingLevel, boolean recentlyHit) {
        super(player, source, drops, lootingLevel, recentlyHit);
    }

    @Override public Player getEntity() { return (Player) super.getEntity(); }
}