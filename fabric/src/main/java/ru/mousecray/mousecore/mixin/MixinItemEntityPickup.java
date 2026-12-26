/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.mixin;

import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.mousecray.mousecore.api.arch.event.MouseEventBus;
import ru.mousecray.mousecore.api.arch.event.entity.player.MousePlayerItemPickupEvent;

@SuppressWarnings("resource")
@Mixin(ItemEntity.class)
public abstract class MixinItemEntityPickup {
    @Inject(method = "playerTouch", at = @At("HEAD"), cancellable = true)
    private void mousecore$onPlayerTouch(Player player, CallbackInfo ci) {
        ItemEntity self = (ItemEntity) (Object) this;
        if (self.level().isClientSide() || self.hasPickUpDelay()) return;
        if (!MouseEventBus.hasListeners(MousePlayerItemPickupEvent.class)) return;
        MousePlayerItemPickupEvent event = MouseEventBus.post(new MousePlayerItemPickupEvent(player, self, self.getItem()));
        if (event.isCanceled()) {
            ci.cancel();
        }
    }
}