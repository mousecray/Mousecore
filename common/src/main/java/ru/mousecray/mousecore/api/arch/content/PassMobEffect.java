/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.content;

import net.minecraft.world.effect.MobEffectCategory;

public class PassMobEffect extends MouseMobEffect {
    public PassMobEffect() { super(MobEffectCategory.NEUTRAL, 0x000000); }
}