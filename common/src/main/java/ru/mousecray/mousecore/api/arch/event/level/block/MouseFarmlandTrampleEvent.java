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

public class MouseFarmlandTrampleEvent extends MouseBlockEvent {
    private final Entity entity;
    private final float  fallDistance;

    public MouseFarmlandTrampleEvent(LevelAccessor level, BlockPos pos, BlockState state, Entity entity, float fallDistance) {
        super(level, pos, state);
        this.entity = entity;
        this.fallDistance = fallDistance;
    }

    @Override public boolean isCancelable() { return true; }

    public Entity getEntity()               { return entity; }
    public float getFallDistance()          { return fallDistance; }
}