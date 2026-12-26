/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.event.entity.player;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;
import ru.mousecray.mousecore.api.arch.event.MouseEventResult;

import javax.annotation.Nullable;

public class MousePlayerInteractBlockEvent extends MousePlayerEvent {
    private final           InteractionHand   hand;
    private final           BlockPos          pos;
    @Nullable private final Direction         face;
    @Nullable private final BlockHitResult    hitResult;
    private final           Action            action;
    private                 MouseEventResult  useBlock           = MouseEventResult.DEFAULT;
    private                 MouseEventResult  useItem            = MouseEventResult.DEFAULT;
    private                 InteractionResult cancellationResult = InteractionResult.PASS;

    public MousePlayerInteractBlockEvent(Player player, InteractionHand hand, BlockPos pos, @Nullable Direction face, @Nullable BlockHitResult hitResult, Action action) {
        super(player);
        this.hand = hand;
        this.pos = pos;
        this.face = face;
        this.hitResult = hitResult;
        this.action = action;
    }

    @Override public boolean isCancelable()                                 { return true; }

    public InteractionHand getHand()                                        { return hand; }
    public BlockPos getPos()                                                { return pos; }
    @Nullable public Direction getFace()                                    { return face; }
    @Nullable public BlockHitResult getHitResult()                          { return hitResult; }
    public Action getAction()                                               { return action; }
    public MouseEventResult getUseBlock()                                   { return useBlock; }
    public void setUseBlock(MouseEventResult useBlock)                      { this.useBlock = useBlock; }
    public MouseEventResult getUseItem()                                    { return useItem; }
    public void setUseItem(MouseEventResult useItem)                        { this.useItem = useItem; }
    public InteractionResult getCancellationResult()                        { return cancellationResult; }
    public void setCancellationResult(InteractionResult cancellationResult) { this.cancellationResult = cancellationResult; }

    public enum Action {
        LEFT_CLICK,
        RIGHT_CLICK
    }
}