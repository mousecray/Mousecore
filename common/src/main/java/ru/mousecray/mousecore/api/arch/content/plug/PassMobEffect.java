/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.content.plug;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

import javax.annotation.Nonnull;

public class PassMobEffect extends MobEffect {
    public PassMobEffect()                                                             { super(MobEffectCategory.NEUTRAL, 0x000000); }
    @Override public void applyEffectTick(@Nonnull LivingEntity entity, int amplifier) { }
    @Override public boolean isDurationEffectTick(int duration, int amplifier)         { return false; }
}