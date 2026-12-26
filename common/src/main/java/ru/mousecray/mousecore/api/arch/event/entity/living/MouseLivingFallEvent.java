/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.event.entity.living;

import net.minecraft.world.entity.LivingEntity;

public class MouseLivingFallEvent extends MouseLivingEvent {
    private float distance;
    private float damageMultiplier;

    public MouseLivingFallEvent(LivingEntity entity, float distance, float damageMultiplier) {
        super(entity);
        this.distance = distance;
        this.damageMultiplier = damageMultiplier;
    }

    @Override public boolean isCancelable()                 { return true; }

    public float getDistance()                              { return distance; }
    public void setDistance(float distance)                 { this.distance = distance; }
    public float getDamageMultiplier()                      { return damageMultiplier; }
    public void setDamageMultiplier(float damageMultiplier) { this.damageMultiplier = damageMultiplier; }
}