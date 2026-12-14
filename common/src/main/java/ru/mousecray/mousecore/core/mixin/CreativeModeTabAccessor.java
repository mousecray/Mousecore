/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.core.mixin;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(CreativeModeTab.class)
public interface CreativeModeTabAccessor {
    @Accessor("displayItemsGenerator") CreativeModeTab.DisplayItemsGenerator mousecore$getDisplayItemsGenerator();
    @Accessor("displayItemsGenerator") @Mutable void mousecore$setDisplayItemsGenerator(CreativeModeTab.DisplayItemsGenerator generator);
    @Accessor("displayName") void mousecore$setDisplayName(Component translatable);
}