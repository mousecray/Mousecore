/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.event.entity.player;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class MousePlayerItemSmeltedEvent extends MousePlayerEvent {
    private final ItemStack smelting;

    public MousePlayerItemSmeltedEvent(Player player, ItemStack smelting) {
        super(player);
        this.smelting = smelting;
    }

    public ItemStack getSmelting() { return smelting; }
}