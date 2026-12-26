/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.mousecray.mousecore.api.arch.event.MouseEventBus;
import ru.mousecray.mousecore.api.arch.event.MouseEventResult;
import ru.mousecray.mousecore.api.arch.event.level.block.MouseCropGrowPostEvent;
import ru.mousecray.mousecore.api.arch.event.level.block.MouseCropGrowPreEvent;

@Mixin(CropBlock.class)
public abstract class MixinCropGrow {
    @Inject(method = "randomTick", at = @At("HEAD"), cancellable = true)
    private void mousecore$onCropGrowPre(BlockState state, ServerLevel level, BlockPos pos, RandomSource random, CallbackInfo ci) {
        if (!MouseEventBus.hasListeners(MouseCropGrowPreEvent.class)) return;
        MouseCropGrowPreEvent event = MouseEventBus.post(new MouseCropGrowPreEvent(level, pos, state));
        if (event.getOutcome() == MouseEventResult.DENY) ci.cancel();
        else if (event.getOutcome() == MouseEventResult.ALLOW) {
            CropBlock self = (CropBlock) (Object) this;
            int       age  = self.getAge(state);
            if (age < self.getMaxAge()) {
                BlockState next = self.getStateForAge(age + 1);
                level.setBlock(pos, next, 2);
                if (MouseEventBus.hasListeners(MouseCropGrowPostEvent.class)) {
                    MouseEventBus.post(new MouseCropGrowPostEvent(level, pos, state, next));
                }
            }
            ci.cancel();
        }
    }

    @Inject(method = "randomTick", at = @At("RETURN"))
    private void mousecore$onCropGrowPost(BlockState state, ServerLevel level, BlockPos pos, RandomSource random, CallbackInfo ci) {
        if (!MouseEventBus.hasListeners(MouseCropGrowPostEvent.class)) return;
        BlockState current = level.getBlockState(pos);
        if (current != state) MouseEventBus.post(new MouseCropGrowPostEvent(level, pos, state, current));
    }
}