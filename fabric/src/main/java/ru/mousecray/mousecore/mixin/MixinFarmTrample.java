/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.mousecray.mousecore.api.arch.event.MouseEventBus;
import ru.mousecray.mousecore.api.arch.event.level.block.MouseFarmlandTrampleEvent;

@Mixin(FarmBlock.class)
public abstract class MixinFarmTrample {
    @Inject(method = "fallOn", at = @At("HEAD"), cancellable = true)
    private void mousecore$onTrample(Level level, BlockState state, BlockPos pos, Entity entity, float fallDistance, CallbackInfo ci) {
        if (!MouseEventBus.hasListeners(MouseFarmlandTrampleEvent.class)) return;
        if (MouseEventBus.post(new MouseFarmlandTrampleEvent(level, pos, state, entity, fallDistance)).isCanceled()) {
            ci.cancel();
        }
    }
}