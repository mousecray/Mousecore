/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.core.mixin;

import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

import javax.annotation.Nullable;

@Mixin(Item.class)
public interface ItemAccessor {
    @Mutable @Accessor("rarity") void mousecore$setRarity(Rarity rarity);
    @Mutable @Accessor("craftingRemainingItem") void mousecore$setCraftingRemainingItem(@Nullable Item item);
    @Mutable @Accessor("maxDamage") void mousecore$setMaxDamage(int maxDamage);
    @Mutable @Accessor("maxStackSize") void mousecore$setMaxStackSize(int maxStackSize);
    @Mutable @Accessor("foodProperties") void mousecore$setFoodProperties(@Nullable FoodProperties foodProperties);
    @Mutable @Accessor("isFireResistant") void mousecore$setFireResistant(boolean isFireResistant);
    @Mutable @Accessor("requiredFeatures") void mousecore$setRequiredFeatures(FeatureFlagSet requiredFeatures);
    @Mutable @Accessor("canRepair") void mousecore$setCanRepair(boolean canRepair);
}