/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.event.level.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;

public class MouseCropGrowPostEvent extends MouseBlockEvent {
    private final BlockState originalState;

    public MouseCropGrowPostEvent(LevelAccessor level, BlockPos pos, BlockState originalState, BlockState state) {
        super(level, pos, state);
        this.originalState = originalState;
    }

    public BlockState getOriginalState() { return originalState; }
}