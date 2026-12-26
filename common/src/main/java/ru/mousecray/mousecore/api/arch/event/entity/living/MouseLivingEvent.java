/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.event.entity.living;

import net.minecraft.world.entity.LivingEntity;
import ru.mousecray.mousecore.api.arch.event.entity.MouseEntityEvent;

public abstract class MouseLivingEvent extends MouseEntityEvent {
    protected MouseLivingEvent(LivingEntity entity) { super(entity); }

    @Override public LivingEntity getEntity()       { return (LivingEntity) super.getEntity(); }
}