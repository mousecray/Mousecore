/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.event.level;

import net.minecraft.world.level.Level;
import ru.mousecray.mousecore.api.arch.event.entity.player.MousePlayerTickEvent;

public class MouseLevelTickEvent extends MouseLevelEvent {
    private final MousePlayerTickEvent.Phase phase;

    public MouseLevelTickEvent(Level level, MousePlayerTickEvent.Phase phase) {
        super(level);
        this.phase = phase;
    }

    @Override public Level getLevel()            { return (Level) super.getLevel(); }
    public MousePlayerTickEvent.Phase getPhase() { return phase; }
}