/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.event.level.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

public class MouseBlockHarvestDropsEvent extends MouseBlockEvent {
    private final Player          player;
    private final List<ItemStack> drops;

    public MouseBlockHarvestDropsEvent(Player player, ServerLevel level, BlockPos pos, BlockState state, List<ItemStack> drops) {
        super(level, pos, state);
        this.player = player;
        this.drops = drops;
    }

    @Override public ServerLevel getLevel() { return (ServerLevel) super.getLevel(); }

    public Player getPlayer()               { return player; }

    public List<ItemStack> getDrops()       { return drops; }
}