/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.mousecray.mousecore.api.arch.event.MouseEventBus;
import ru.mousecray.mousecore.api.arch.event.level.block.MouseBlockPlaceEvent;

import javax.annotation.Nullable;

@Mixin(BlockItem.class)
public abstract class MixinBlockItemPlace {
    @Shadow @Nullable protected abstract BlockState getPlacementState(BlockPlaceContext context);

    @Inject(method = "place", at = @At("HEAD"), cancellable = true)
    private void mousecore$onPlace(BlockPlaceContext context, CallbackInfoReturnable<InteractionResult> cir) {
        if (!MouseEventBus.hasListeners(MouseBlockPlaceEvent.class) || !context.canPlace()) return;
        BlockState placed = getPlacementState(context);
        if (placed == null) return;
        Level      level   = context.getLevel();
        BlockPos   pos     = context.getClickedPos();
        BlockState against = level.getBlockState(pos.relative(context.getClickedFace().getOpposite()));
        if (MouseEventBus.post(new MouseBlockPlaceEvent(level, pos, placed, against, context.getPlayer())).isCanceled()) {
            cir.setReturnValue(InteractionResult.FAIL);
        }
    }
}