/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.event.entity.player;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

public class MousePlayerInteractEntityEvent extends MousePlayerEvent {
    private final InteractionHand   hand;
    private final Entity            target;
    private       InteractionResult cancellationResult = InteractionResult.PASS;

    public MousePlayerInteractEntityEvent(Player player, InteractionHand hand, Entity target) {
        super(player);
        this.hand = hand;
        this.target = target;
    }

    @Override public boolean isCancelable()                                 { return true; }

    public InteractionHand getHand()                                        { return hand; }
    public Entity getTarget()                                               { return target; }
    public InteractionResult getCancellationResult()                        { return cancellationResult; }
    public void setCancellationResult(InteractionResult cancellationResult) { this.cancellationResult = cancellationResult; }
}