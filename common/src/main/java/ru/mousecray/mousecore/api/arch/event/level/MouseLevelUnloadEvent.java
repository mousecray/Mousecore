/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.event.level;

import net.minecraft.world.level.LevelAccessor;

public class MouseLevelUnloadEvent extends MouseLevelEvent {
    public MouseLevelUnloadEvent(LevelAccessor level) { super(level); }
}