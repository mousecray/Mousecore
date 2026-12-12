/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.content;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;


public interface MouseEntity {
    @SuppressWarnings("unchecked")
    default EntityType<? extends MouseEntity> type() {
        return (EntityType<? extends MouseEntity>) ((Entity) this).getType();
    }
}