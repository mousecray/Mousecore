/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.mixin;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.FurnaceResultSlot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.mousecray.mousecore.api.arch.event.MouseEventBus;
import ru.mousecray.mousecore.api.arch.event.entity.player.MousePlayerItemSmeltedEvent;

@Mixin(FurnaceResultSlot.class)
public abstract class MixinFurnaceSmelt {
    @Shadow @Final private Player player;

    @Inject(method = "checkTakeAchievements", at = @At("HEAD"))
    private void mousecore$onItemSmelted(ItemStack stack, CallbackInfo ci) {
        if (MouseEventBus.hasListeners(MousePlayerItemSmeltedEvent.class)) {
            MouseEventBus.post(new MousePlayerItemSmeltedEvent(player, stack));
        }
    }
}