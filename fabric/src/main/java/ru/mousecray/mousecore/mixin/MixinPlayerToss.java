/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.mixin;

import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.mousecray.mousecore.api.arch.event.MouseEventBus;
import ru.mousecray.mousecore.api.arch.event.entity.player.MousePlayerItemTossEvent;

@Mixin(Player.class)
public abstract class MixinPlayerToss {
    @Inject(
            method = "drop(Lnet/minecraft/world/item/ItemStack;ZZ)Lnet/minecraft/world/entity/item/ItemEntity;",
            at = @At("RETURN"),
            cancellable = true
    )
    private void mousecore$onItemToss(
            ItemStack itemStack,
            boolean dropAround,
            boolean includeThrowerName,
            CallbackInfoReturnable<ItemEntity> cir
    ) {
        if (dropAround) return;
        ItemEntity dropped = cir.getReturnValue();
        if (dropped == null) return;
        if (!MouseEventBus.hasListeners(MousePlayerItemTossEvent.class)) return;
        Player                   player = (Player) (Object) this;
        MousePlayerItemTossEvent event  = MouseEventBus.post(new MousePlayerItemTossEvent(player, dropped));
        if (event.isCanceled()) {
            dropped.discard();
            cir.setReturnValue(null);
        }
    }
}