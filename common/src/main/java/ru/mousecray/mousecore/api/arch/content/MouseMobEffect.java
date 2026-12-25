/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.content;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

import javax.annotation.Nonnull;

public abstract class MouseMobEffect extends MobEffect {
    public MouseMobEffect(MobEffectCategory category, int color)                       { super(category, color); }

    @Override public void applyEffectTick(@Nonnull LivingEntity entity, int amplifier) { }

    @Override public boolean isDurationEffectTick(int duration, int amplifier)         { return false; }
}