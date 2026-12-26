/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.event.level.chunk;

import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.chunk.ChunkAccess;

public class MouseChunkUnloadEvent extends MouseChunkEvent {
    public MouseChunkUnloadEvent(LevelAccessor level, ChunkAccess chunk) { super(level, chunk); }
}