/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.event.entity;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import ru.mousecray.mousecore.api.arch.event.entity.living.MouseLivingEvent;

public class MouseLivingDamageEvent extends MouseLivingEvent {
    private final DamageSource source;
    private       float        amount;

    public MouseLivingDamageEvent(LivingEntity entity, DamageSource source, float amount) {
        super(entity);
        this.source = source;
        this.amount = amount;
    }

    @Override public boolean isCancelable() { return true; }

    public DamageSource getSource()         { return source; }
    public float getAmount()                { return amount; }
    public void setAmount(float amount)     { this.amount = amount; }
}