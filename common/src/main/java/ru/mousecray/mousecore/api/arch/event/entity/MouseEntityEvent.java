/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.event.entity;

import net.minecraft.world.entity.Entity;
import ru.mousecray.mousecore.api.arch.event.MouseEvent;

public abstract class MouseEntityEvent extends MouseEvent {
    private final Entity entity;

    protected MouseEntityEvent(Entity entity) { this.entity = entity; }

    public Entity getEntity()                 { return entity; }
}