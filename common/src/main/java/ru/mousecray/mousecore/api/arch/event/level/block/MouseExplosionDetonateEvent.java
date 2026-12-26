/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.event.level.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import ru.mousecray.mousecore.api.arch.event.MouseEvent;

import java.util.List;

public class MouseExplosionDetonateEvent extends MouseEvent {
    private final Level          level;
    private final Explosion      explosion;
    private final List<Entity>   affectedEntities;
    private final List<BlockPos> affectedBlocks;

    public MouseExplosionDetonateEvent(Level level, Explosion explosion, List<Entity> affectedEntities, List<BlockPos> affectedBlocks) {
        this.level = level;
        this.explosion = explosion;
        this.affectedEntities = affectedEntities;
        this.affectedBlocks = affectedBlocks;
    }

    public Level getLevel()                   { return level; }

    public Explosion getExplosion()           { return explosion; }
    public List<Entity> getAffectedEntities() { return affectedEntities; }
    public List<BlockPos> getAffectedBlocks() { return affectedBlocks; }
}