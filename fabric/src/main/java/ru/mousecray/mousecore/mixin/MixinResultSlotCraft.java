/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.mixin;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.mousecray.mousecore.api.arch.event.MouseEventBus;
import ru.mousecray.mousecore.api.arch.event.entity.player.MousePlayerItemCraftedEvent;

@Mixin(ResultSlot.class)
public abstract class MixinResultSlotCraft {
    @Shadow @Final private CraftingContainer craftSlots;
    @Shadow @Final private Player            player;

    @Inject(method = "checkTakeAchievements", at = @At("HEAD"))
    private void mousecore$onItemCrafted(ItemStack stack, CallbackInfo ci) {
        if (MouseEventBus.hasListeners(MousePlayerItemCraftedEvent.class)) {
            MouseEventBus.post(new MousePlayerItemCraftedEvent(player, stack, craftSlots));
        }
    }
}