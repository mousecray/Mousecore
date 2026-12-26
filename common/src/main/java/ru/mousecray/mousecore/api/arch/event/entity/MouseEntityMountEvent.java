/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.event.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

public class MouseEntityMountEvent extends MouseEntityEvent {
    private final Entity  entityBeingMounted;
    private final Level   level;
    private final boolean isMounting;

    public MouseEntityMountEvent(Entity entityMounting, Entity entityBeingMounted, Level level, boolean isMounting) {
        super(entityMounting);
        this.entityBeingMounted = entityBeingMounted;
        this.level = level;
        this.isMounting = isMounting;
    }

    @Override public boolean isCancelable() { return true; }

    public Entity getEntityMounting()       { return getEntity(); }
    public Entity getEntityBeingMounted()   { return entityBeingMounted; }
    public Level getLevel()                 { return level; }
    public boolean isMounting()             { return isMounting; }
}