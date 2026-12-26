/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.event.entity.living;

import net.minecraft.world.entity.LivingEntity;

public class MouseLivingHealEvent extends MouseLivingEvent {
    private float amount;

    public MouseLivingHealEvent(LivingEntity entity, float amount) {
        super(entity);
        this.amount = amount;
    }

    @Override public boolean isCancelable() { return true; }

    public float getAmount()                { return amount; }
    public void setAmount(float amount)     { this.amount = amount; }
}