/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.event.level.chunk;

import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.chunk.ChunkAccess;
import ru.mousecray.mousecore.api.arch.event.level.MouseLevelEvent;

public abstract class MouseChunkEvent extends MouseLevelEvent {
    private final ChunkAccess chunk;

    protected MouseChunkEvent(LevelAccessor level, ChunkAccess chunk) {
        super(level);
        this.chunk = chunk;
    }

    public ChunkAccess getChunk() { return chunk; }
}