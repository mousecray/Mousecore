/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.event.level;

import net.minecraft.world.level.LevelAccessor;
import ru.mousecray.mousecore.api.arch.event.MouseEvent;

public abstract class MouseLevelEvent extends MouseEvent {
    private final LevelAccessor level;

    protected MouseLevelEvent(LevelAccessor level) { this.level = level; }

    public LevelAccessor getLevel()                { return level; }
}