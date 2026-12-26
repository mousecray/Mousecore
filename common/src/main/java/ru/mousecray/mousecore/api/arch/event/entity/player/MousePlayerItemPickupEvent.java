/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.event.entity.player;

import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class MousePlayerItemPickupEvent extends MousePlayerEvent {
    private final ItemEntity itemEntity;
    private final ItemStack  stack;

    public MousePlayerItemPickupEvent(Player player, ItemEntity itemEntity, ItemStack stack) {
        super(player);
        this.itemEntity = itemEntity;
        this.stack = stack;
    }

    @Override public boolean isCancelable() { return true; }

    public ItemEntity getItemEntity()       { return itemEntity; }

    public ItemStack getStack()             { return stack; }
}