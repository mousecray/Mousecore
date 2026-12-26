/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.event.level;

import net.minecraft.world.level.LevelAccessor;

public class MouseLevelSaveEvent extends MouseLevelEvent {
    public MouseLevelSaveEvent(LevelAccessor level) { super(level); }
}