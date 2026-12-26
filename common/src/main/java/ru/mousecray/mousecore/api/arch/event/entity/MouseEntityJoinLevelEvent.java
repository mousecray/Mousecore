/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.event.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

public class MouseEntityJoinLevelEvent extends MouseEntityEvent {
    private final Level   level;
    private final boolean loadedFromDisk;

    public MouseEntityJoinLevelEvent(Entity entity, Level level, boolean loadedFromDisk) {
        super(entity);
        this.level = level;
        this.loadedFromDisk = loadedFromDisk;
    }

    @Override public boolean isCancelable() { return true; }

    public Level getLevel()                 { return level; }
    public boolean isLoadedFromDisk()       { return loadedFromDisk; }
}