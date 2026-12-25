/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.content.build;

import com.google.common.collect.Lists;
import com.mojang.datafixers.util.Pair;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.flag.FeatureFlag;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;

import javax.annotation.Nullable;
import java.util.List;
import java.util.function.Supplier;

public final class ItemBuilder {
    private           int             maxStackSize     = 64;
    private           int             maxDamage;
    @Nullable private Item            craftingRemainingItem;
    private           Rarity          rarity           = Rarity.COMMON;
    @Nullable private FoodProperties  foodProperties;
    private           boolean         isFireResistant;
    private           FeatureFlagSet  requiredFeatures = FeatureFlags.VANILLA_SET;
    private           boolean         canRepair        = true;
    private           CreativeModeTab tab;

    public static ItemBuilder create()     { return new ItemBuilder(); }

    public FoodPropertiesBuilder setFood() { return new FoodPropertiesBuilder(); }

    public void setMaxStackSize(int stackSize) {
        if (maxDamage > 0) throw new RuntimeException("Unable to have damage AND stack.");
        else maxStackSize = stackSize;
    }


    public void setDurability(int durability) {
        maxDamage = durability;
        maxStackSize = 1;
    }

    public void setDefaultDurability(int durability)         { if (maxDamage == 0) setDurability(durability); }
    public void setUseResult(Item result)                    { craftingRemainingItem = result; }
    public void setRarity(Rarity rarity)                     { this.rarity = rarity; }
    public void setFireResistant()                           { isFireResistant = true; }
    public void setNoRepair()                                { canRepair = false; }
    public void setCreativeTab(CreativeModeTab tab)          { this.tab = tab; }

    public void setRequiredFeatures(FeatureFlag... features) { requiredFeatures = FeatureFlags.REGISTRY.subset(features); }

    public ItemBuilderResult build() {
        return new ItemBuilderResult(rarity, craftingRemainingItem, maxDamage, maxStackSize, foodProperties, isFireResistant, requiredFeatures, canRepair, tab);
    }

    public static final class ItemBuilderResult {
        private final           Rarity          rarity;
        @Nullable private final Item            craftingRemainingItem;
        private final           int             maxDamage;
        private final           int             maxStackSize;
        @Nullable private final FoodProperties  foodProperties;
        private final           boolean         isFireResistant;
        private final           FeatureFlagSet  requiredFeatures;
        private final           boolean         canRepair;
        private final           CreativeModeTab tab;

        private ItemBuilderResult(
                Rarity rarity, @Nullable Item craftingRemainingItem, int maxDamage, int maxStackSize, @Nullable FoodProperties foodProperties,
                boolean isFireResistant, FeatureFlagSet requiredFeatures, boolean canRepair, CreativeModeTab tab
        ) {
            this.rarity = rarity;
            this.craftingRemainingItem = craftingRemainingItem;
            this.maxDamage = maxDamage;
            this.maxStackSize = maxStackSize;
            this.foodProperties = foodProperties;
            this.isFireResistant = isFireResistant;
            this.requiredFeatures = requiredFeatures;
            this.canRepair = canRepair;
            this.tab = tab;
        }

        public Rarity getRarity()                           { return rarity; }
        @Nullable public Item getCraftingRemainingItem()    { return craftingRemainingItem; }
        public int getMaxDamage()                           { return maxDamage; }
        public int getMaxStackSize()                        { return maxStackSize; }
        @Nullable public FoodProperties getFoodProperties() { return foodProperties; }
        public boolean isFireResistant()                    { return isFireResistant; }
        public FeatureFlagSet getRequiredFeatures()         { return requiredFeatures; }
        public boolean canRepair()                          { return canRepair; }
        public CreativeModeTab getCreativeTab()             { return tab; }
    }

    public class FoodPropertiesBuilder {
        private       int                                            nutrition;
        private       float                                          saturationModifier;
        private       boolean                                        isMeat;
        private       boolean                                        canAlwaysEat;
        private       boolean                                        fastFood;
        private final List<Pair<Supplier<MobEffectInstance>, Float>> effects = Lists.newArrayList();

        public FoodPropertiesBuilder setNutrition(int value) {
            nutrition = value;
            return this;
        }

        public FoodPropertiesBuilder setSaturationMod(float value) {
            saturationModifier = value;
            return this;
        }

        public FoodPropertiesBuilder setIsMeat() {
            isMeat = true;
            return this;
        }

        public FoodPropertiesBuilder setAlwaysEat() {
            canAlwaysEat = true;
            return this;
        }

        public FoodPropertiesBuilder setFast() {
            fastFood = true;
            return this;
        }

        public FoodPropertiesBuilder addEffect(Supplier<MobEffectInstance> effect, float probability) {
            effects.add(Pair.of(effect, probability));
            return this;
        }

        public FoodPropertiesBuilder addEffect(MobEffectInstance effect, float probability) {
            effects.add(Pair.of(() -> effect, probability));
            return this;
        }

        public void build() {
            FoodProperties.Builder b = new FoodProperties.Builder()
                    .nutrition(nutrition)
                    .saturationMod(saturationModifier);
            if (isMeat) b.meat();
            if (canAlwaysEat) b.alwaysEat();
            if (fastFood) b.fast();
            for (Pair<Supplier<MobEffectInstance>, Float> e : effects) b.effect(e.getFirst(), e.getSecond());
            foodProperties = b.build();
        }
    }
}