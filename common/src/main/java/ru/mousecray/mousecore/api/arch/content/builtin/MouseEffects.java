/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.content.builtin;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.item.alchemy.Potion;
import ru.mousecray.mousecore.api.arch.ctx.common.MouseEffectContext;
import ru.mousecray.mousecore.api.arch.loader.common.MouseEffectLoader;
import ru.mousecray.mousecore.api.platform.PlatformHelper;

public final class MouseEffects implements MouseEffectLoader {
    public static final MobEffect PASS        = PlatformHelper.getInstance().createPassMobEffect();
    public static final Potion    PASS_POTION = new Potion();

    @Override
    public void create(MouseEffectContext ctx) {
        ctx.createPotion(ctx.id("pass"), PASS_POTION);
    }
}