/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.event.entity.player;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class MousePlayerItemCraftedEvent extends MousePlayerEvent {
    private final ItemStack crafting;
    private final Container inventory;

    public MousePlayerItemCraftedEvent(Player player, ItemStack crafting, Container inventory) {
        super(player);
        this.crafting = crafting;
        this.inventory = inventory;
    }

    public ItemStack getCrafting()  { return crafting; }
    public Container getInventory() { return inventory; }
}