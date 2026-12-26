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
import ru.mousecray.mousecore.api.arch.event.MouseEventResult;

public class MouseCropGrowPreEvent extends MouseBlockEvent {
    private MouseEventResult outcome = MouseEventResult.DEFAULT;

    public MouseCropGrowPreEvent(LevelAccessor level, BlockPos pos, BlockState state) { super(level, pos, state); }

    public MouseEventResult getOutcome()                                              { return outcome; }
    public void setOutcome(MouseEventResult outcome)                                  { this.outcome = outcome; }
}