/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.mousecray.mousecore.event.FabricPlayerEvents;

@Mixin(ServerLevel.class)
public abstract class MixinServerLevelCapture {
    @Inject(method = "addFreshEntity", at = @At("HEAD"), cancellable = true)
    private void mousecore$captureEntityDrop(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (entity instanceof ItemEntity itemEntity && FabricPlayerEvents.tryCaptureDrop(itemEntity)) cir.setReturnValue(true);
    }
}