/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.event.entity.living;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;

public class MouseLivingAllowDeathEvent extends MouseLivingEvent {
    private final DamageSource source;

    public MouseLivingAllowDeathEvent(LivingEntity entity, DamageSource source) {
        super(entity);
        this.source = source;
    }

    @Override public boolean isCancelable() { return true; }

    public DamageSource getSource()         { return source; }
}