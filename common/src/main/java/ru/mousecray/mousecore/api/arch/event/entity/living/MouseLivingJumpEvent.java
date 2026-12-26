/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.event.entity.living;

import net.minecraft.world.entity.LivingEntity;

public class MouseLivingJumpEvent extends MouseLivingEvent {
    public MouseLivingJumpEvent(LivingEntity entity) { super(entity); }
}