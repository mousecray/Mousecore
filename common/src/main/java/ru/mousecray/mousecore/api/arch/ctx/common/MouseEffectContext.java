/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.ctx.common;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.item.alchemy.Potion;

import java.util.function.Supplier;

public interface MouseEffectContext {
    ResourceLocation id(String path);

    <T extends MobEffect> T createEffect(ResourceLocation id, Supplier<T> supplier);

    default <T extends MobEffect> T createEffect(ResourceLocation id, T instance) {
        return createEffect(id, (Supplier<T>) () -> instance);
    }

    <T extends Potion> T createPotion(ResourceLocation id, Supplier<T> supplier);

    default <T extends Potion> T createPotion(ResourceLocation id, T instance) {
        return createPotion(id, (Supplier<T>) () -> instance);
    }

    boolean isEffectRegistered(ResourceLocation id);
    boolean isEffectRegistered(MobEffect instance);

    boolean isPotionRegistered(ResourceLocation id);
    boolean isPotionRegistered(Potion instance);
}