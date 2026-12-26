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
import ru.mousecray.mousecore.api.arch.event.MouseEvent;

public abstract class MouseBlockEvent extends MouseEvent {
    private final LevelAccessor level;
    private final BlockPos      pos;
    private final BlockState    state;

    protected MouseBlockEvent(LevelAccessor level, BlockPos pos, BlockState state) {
        this.level = level;
        this.pos = pos;
        this.state = state;
    }

    public LevelAccessor getLevel() { return level; }
    public BlockPos getPos()        { return pos; }
    public BlockState getState()    { return state; }
}