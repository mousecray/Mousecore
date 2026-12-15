/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.core.arch.content;

import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import ru.mousecray.mousecore.api.arch.content.MouseBlock;
import ru.mousecray.mousecore.api.arch.content.MouseItem;
import ru.mousecray.mousecore.core.mixin.CreativeModeTabAccessor;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public final class MouseTabManager {
    private static final Map<CreativeModeTab, List<Item>> TAB_ITEMS       = new ConcurrentHashMap<>();
    private static final Set<CreativeModeTab>             REGISTERED_TABS = ConcurrentHashMap.newKeySet();

    private MouseTabManager() { }

    public static void trackTab(CreativeModeTab tab) {
        if (tab != null) REGISTERED_TABS.add(tab);
    }

    public static void trackItem(Item item) {
        if (item instanceof MouseItem mouseItem) {
            CreativeModeTab tab = mouseItem.getCreativeTab();
            if (tab != null) trackItem(tab, item);
        }
    }

    public static void trackBlock(Block block, Item item) {
        if (item instanceof MouseItem mouseItem) {
            CreativeModeTab tab = mouseItem.getCreativeTab();
            if (tab != null) {
                trackItem(tab, item);
                return;
            }
        }
        if (block instanceof MouseBlock mouseBlock) {
            CreativeModeTab tab = mouseBlock.getCreativeTab();
            if (tab != null) trackItem(tab, item);
        }
    }

    public static void trackItem(CreativeModeTab tab, Item item) {
        if (tab == null || item == null) return;
        TAB_ITEMS.computeIfAbsent(tab, k -> new CopyOnWriteArrayList<>()).add(item);
    }

    public static void finalizeTabs() {
        for (Map.Entry<CreativeModeTab, List<Item>> entry : TAB_ITEMS.entrySet()) {
            CreativeModeTab tab = entry.getKey();
            if (tab.getType() == CreativeModeTab.Type.SEARCH) continue;
            List<Item> items = new ArrayList<>(entry.getValue());
            if (items.isEmpty()) continue;

            CreativeModeTabAccessor               accessor = (CreativeModeTabAccessor) tab;
            CreativeModeTab.DisplayItemsGenerator original = accessor.mousecore$getDisplayItemsGenerator();

            accessor.mousecore$setDisplayItemsGenerator((parameters, output) -> {
                if (original != null) original.accept(parameters, output);
                for (Item item : items) output.accept(new ItemStack(item));
            });
        }
        TAB_ITEMS.clear();
    }
}