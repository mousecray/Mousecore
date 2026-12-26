/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.event.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

public class MouseEntityLeaveLevelEvent extends MouseEntityEvent {
    private final Level level;

    public MouseEntityLeaveLevelEvent(Entity entity, Level level) {
        super(entity);
        this.level = level;
    }

    public Level getLevel() { return level; }
}