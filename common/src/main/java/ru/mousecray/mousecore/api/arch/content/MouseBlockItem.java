/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.content;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.level.block.Block;
import ru.mousecray.mousecore.api.arch.content.build.ItemBuilder;
import ru.mousecray.mousecore.api.arch.content.build.MCContext;
import ru.mousecray.mousecore.core.mixin.ItemAccessor;

import javax.annotation.Nullable;

public class MouseBlockItem extends BlockItem {
    @Nullable
    private final CreativeModeTab tab;

    public MouseBlockItem(Block block, MCContext context) {
        super(block, new Properties());
        ItemBuilder b = ItemBuilder.create();
        createProperties(b, context);
        ItemBuilder.ItemBuilderResult r   = b.build();
        ItemAccessor                  acc = (ItemAccessor) this;
        acc.mousecore$setRarity(r.getRarity());
        acc.mousecore$setCraftingRemainingItem(r.getCraftingRemainingItem());
        acc.mousecore$setMaxDamage(r.getMaxDamage());
        acc.mousecore$setMaxStackSize(r.getMaxStackSize());
        acc.mousecore$setFoodProperties(r.getFoodProperties());
        acc.mousecore$setFireResistant(r.isFireResistant());
        acc.mousecore$setRequiredFeatures(r.getRequiredFeatures());
        acc.mousecore$setCanRepair(r.canRepair());

        CreativeModeTab resolvedTab = r.getCreativeTab();
        if (resolvedTab == null && block instanceof MouseBlock mb) {
            resolvedTab = mb.getCreativeTab();
        }
        tab = resolvedTab;
    }

    public void createProperties(ItemBuilder b, MCContext context) { }

    @Nullable
    public final CreativeModeTab getCreativeTab() {
        return tab;
    }

    @Nullable
    public ResourceLocation getModelLocation(ResourceLocation itemId) {
        return ResourceLocation.fromNamespaceAndPath(itemId.getNamespace(), "item/" + itemId.getPath());
    }
}