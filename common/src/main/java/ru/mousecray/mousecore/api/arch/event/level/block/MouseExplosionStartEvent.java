/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.event.level.block;

import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import ru.mousecray.mousecore.api.arch.event.MouseEvent;

public class MouseExplosionStartEvent extends MouseEvent {
    private final Level     level;
    private final Explosion explosion;

    public MouseExplosionStartEvent(Level level, Explosion explosion) {
        this.level = level;
        this.explosion = explosion;
    }

    @Override public boolean isCancelable() { return true; }

    public Level getLevel()                 { return level; }
    public Explosion getExplosion()         { return explosion; }
}