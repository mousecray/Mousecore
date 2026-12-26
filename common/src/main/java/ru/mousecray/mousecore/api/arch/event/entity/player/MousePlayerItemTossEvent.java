/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.event.entity.player;

import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;

public class MousePlayerItemTossEvent extends MousePlayerEvent {
    private final ItemEntity itemEntity;

    public MousePlayerItemTossEvent(Player player, ItemEntity itemEntity) {
        super(player);
        this.itemEntity = itemEntity;
    }

    @Override public boolean isCancelable() { return true; }

    public ItemEntity getItemEntity()       { return itemEntity; }
}