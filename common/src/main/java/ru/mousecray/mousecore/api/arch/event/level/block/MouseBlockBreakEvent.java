/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.event.level.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;

public class MouseBlockBreakEvent extends MouseBlockEvent {
    private final Player player;
    private       int    expToDrop;

    public MouseBlockBreakEvent(LevelAccessor level, BlockPos pos, BlockState state, Player player, int expToDrop) {
        super(level, pos, state);
        this.player = player;
        this.expToDrop = expToDrop;
    }

    @Override public boolean isCancelable() { return true; }

    public Player getPlayer()               { return player; }
    public int getExpToDrop()               { return expToDrop; }
    public void setExpToDrop(int expToDrop) { this.expToDrop = expToDrop; }
}