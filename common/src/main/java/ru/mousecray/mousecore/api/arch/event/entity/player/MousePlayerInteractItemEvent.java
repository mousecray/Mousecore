/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.event.entity.player;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class MousePlayerInteractItemEvent extends MousePlayerEvent {
    private final InteractionHand   hand;
    private final ItemStack         itemStack;
    private       InteractionResult cancellationResult = InteractionResult.PASS;

    public MousePlayerInteractItemEvent(Player player, InteractionHand hand, ItemStack itemStack) {
        super(player);
        this.hand = hand;
        this.itemStack = itemStack;
    }

    @Override public boolean isCancelable()                                 { return true; }

    public InteractionHand getHand()                                        { return hand; }
    public ItemStack getItemStack()                                         { return itemStack; }
    public InteractionResult getCancellationResult()                        { return cancellationResult; }
    public void setCancellationResult(InteractionResult cancellationResult) { this.cancellationResult = cancellationResult; }
}