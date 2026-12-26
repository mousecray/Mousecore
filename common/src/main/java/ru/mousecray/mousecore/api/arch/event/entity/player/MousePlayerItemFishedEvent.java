/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.event.entity.player;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class MousePlayerItemFishedEvent extends MousePlayerEvent {
    private final List<ItemStack> drops;

    public MousePlayerItemFishedEvent(Player player, List<ItemStack> drops) {
        super(player);
        this.drops = drops;
    }

    @Override public boolean isCancelable() { return true; }

    public List<ItemStack> getDrops()       { return drops; }
}