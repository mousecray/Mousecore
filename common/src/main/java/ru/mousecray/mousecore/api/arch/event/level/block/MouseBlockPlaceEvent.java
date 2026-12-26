/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.event.level.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;

public class MouseBlockPlaceEvent extends MouseBlockEvent {
    @Nullable private final Entity     entity;
    private final           BlockState placedBlock;
    private final           BlockState placedAgainst;

    public MouseBlockPlaceEvent(LevelAccessor level, BlockPos pos, BlockState placedBlock, BlockState placedAgainst, @Nullable Entity entity) {
        super(level, pos, placedBlock);
        this.entity = entity;
        this.placedBlock = placedBlock;
        this.placedAgainst = placedAgainst;
    }

    @Override public boolean isCancelable() { return true; }

    @Nullable public Entity getEntity()     { return entity; }
    public BlockState getPlacedBlock()      { return placedBlock; }
    public BlockState getPlacedAgainst()    { return placedAgainst; }
}