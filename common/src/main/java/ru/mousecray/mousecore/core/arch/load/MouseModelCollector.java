/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.core.arch.load;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import ru.mousecray.mousecore.api.arch.content.MouseBlock;
import ru.mousecray.mousecore.api.arch.content.MouseItem;

import java.util.function.Consumer;

public final class MouseModelCollector {

    private MouseModelCollector() { }

    @SuppressWarnings("deprecation")
    public static void collect(Consumer<ResourceLocation> blockModels, Consumer<ResourceLocation> itemModels) {
        for (Block block : BuiltInRegistries.BLOCK) {
            if (!(block instanceof MouseBlock mb)) continue;
            ResourceLocation id         = BuiltInRegistries.BLOCK.getKey(block);
            ResourceLocation blockModel = mb.getBlockModelLocation(id);
            if (blockModel != null) blockModels.accept(blockModel);
            ResourceLocation itemModel = mb.getItemModelLocation(id);
            if (itemModel != null) itemModels.accept(itemModel);
        }

        for (Item item : BuiltInRegistries.ITEM) {
            if (!(item instanceof MouseItem mi)) continue;
            ResourceLocation id    = BuiltInRegistries.ITEM.getKey(item);
            ResourceLocation model = mi.getModelLocation(id);
            if (model != null) itemModels.accept(model);
        }
    }
}