/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.content;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

import javax.annotation.Nullable;


public abstract class MouseBlock extends Block {

    public MouseBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    public BlockItem createBlockItem() {
        return new BlockItem(this, new Item.Properties());
    }


    @Nullable
    public ResourceLocation getBlockModelLocation(ResourceLocation blockId) {
        return ResourceLocation.fromNamespaceAndPath(blockId.getNamespace(), "block/" + blockId.getPath());
    }

    @Nullable
    public ResourceLocation getItemModelLocation(ResourceLocation blockId) {
        return ResourceLocation.fromNamespaceAndPath(blockId.getNamespace(), "item/" + blockId.getPath());
    }
}