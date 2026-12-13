/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.core.mixin;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.mousecray.mousecore.api.arch.content.plug.PassMobEffect;

@Mixin(LivingEntity.class)
public abstract class MixinLivingEntityPassEffect {
    @Inject(method = "canBeAffected", at = @At("HEAD"), cancellable = true)
    private void mousecore$rejectPassEffect(MobEffectInstance instance, CallbackInfoReturnable<Boolean> cir) {
        if (instance.getEffect() instanceof PassMobEffect) {
            cir.setReturnValue(false);
        }
    }
}