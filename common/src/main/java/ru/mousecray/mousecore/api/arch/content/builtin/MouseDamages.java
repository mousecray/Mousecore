/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.content.builtin;

import net.minecraft.world.damagesource.DamageScaling;
import net.minecraft.world.damagesource.DamageType;
import ru.mousecray.mousecore.api.arch.loader.common.MouseDamageLoader;
import ru.mousecray.mousecore.api.utils.MouseStaticData;

public final class MouseDamages implements MouseDamageLoader {
    public static final DamageType PASS = new DamageType(
            MouseStaticData.MOUSECORE_MOD_ID + ".pass",
            DamageScaling.NEVER,
            0.0f
    );
}