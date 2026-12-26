/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.mixin;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.mousecray.mousecore.api.arch.event.MouseEventBus;
import ru.mousecray.mousecore.api.arch.event.entity.MouseLivingAttackEvent;
import ru.mousecray.mousecore.api.arch.event.entity.MouseLivingDamageEvent;
import ru.mousecray.mousecore.api.arch.event.entity.MouseLivingExperienceDropEvent;
import ru.mousecray.mousecore.api.arch.event.entity.living.*;
import ru.mousecray.mousecore.api.arch.event.entity.player.MousePlayerDropsEvent;
import ru.mousecray.mousecore.event.FabricPlayerEvents;

import javax.annotation.Nullable;
import java.util.List;

@SuppressWarnings("resource")
@Mixin(LivingEntity.class)
public abstract class MixinLivingEntityEvents {
    @Shadow @Nullable protected Player lastHurtByPlayer;

    @Shadow protected abstract void actuallyHurt(DamageSource source, float damageAmount);

    @Unique private boolean mousecore$inModifiedHurt;
    @Unique private boolean mousecore$inModifiedDamage;
    @Unique private boolean mousecore$inModifiedHeal;
    @Unique private boolean mousecore$inModifiedFall;
    @Unique private boolean mousecore$capturingDrops;

    @Inject(method = "hurt", at = @At("HEAD"), cancellable = true)
    private void mousecore$onHurt(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        if (mousecore$inModifiedHurt) return;
        LivingEntity self = (LivingEntity) (Object) this;

        if (MouseEventBus.hasListeners(MouseLivingAttackEvent.class)) {
            if (MouseEventBus.post(new MouseLivingAttackEvent(self, source, amount)).isCanceled()) {
                cir.setReturnValue(false);
                return;
            }
        }

        if (!MouseEventBus.hasListeners(MouseLivingHurtEvent.class)) return;
        MouseLivingHurtEvent event = MouseEventBus.post(new MouseLivingHurtEvent(self, source, amount));
        if (event.isCanceled()) {
            cir.setReturnValue(false);
        } else if (event.getAmount() != amount) {
            mousecore$inModifiedHurt = true;
            try {
                cir.setReturnValue(self.hurt(source, event.getAmount()));
            } finally {
                mousecore$inModifiedHurt = false;
            }
        }
    }

    @Inject(method = "actuallyHurt", at = @At("HEAD"), cancellable = true)
    private void mousecore$onActuallyHurt(DamageSource source, float damageAmount, CallbackInfo ci) {
        if (mousecore$inModifiedDamage || !MouseEventBus.hasListeners(MouseLivingDamageEvent.class)) return;
        LivingEntity           self  = (LivingEntity) (Object) this;
        MouseLivingDamageEvent event = MouseEventBus.post(new MouseLivingDamageEvent(self, source, damageAmount));
        if (event.isCanceled()) {
            ci.cancel();
        } else if (event.getAmount() != damageAmount) {
            mousecore$inModifiedDamage = true;
            try {
                actuallyHurt(source, event.getAmount());
            } finally {
                mousecore$inModifiedDamage = false;
            }
            ci.cancel();
        }
    }

    @Inject(method = "heal", at = @At("HEAD"), cancellable = true)
    private void mousecore$onHeal(float healAmount, CallbackInfo ci) {
        if (mousecore$inModifiedHeal || !MouseEventBus.hasListeners(MouseLivingHealEvent.class)) return;
        LivingEntity         self  = (LivingEntity) (Object) this;
        MouseLivingHealEvent event = MouseEventBus.post(new MouseLivingHealEvent(self, healAmount));
        if (event.isCanceled()) {
            ci.cancel();
        } else if (event.getAmount() != healAmount) {
            mousecore$inModifiedHeal = true;
            try {
                self.heal(event.getAmount());
            } finally {
                mousecore$inModifiedHeal = false;
            }
            ci.cancel();
        }
    }

    @Inject(method = "jumpFromGround", at = @At("RETURN"))
    private void mousecore$onJump(CallbackInfo ci) {
        if (MouseEventBus.hasListeners(MouseLivingJumpEvent.class)) {
            MouseEventBus.post(new MouseLivingJumpEvent((LivingEntity) (Object) this));
        }
    }

    @Inject(method = "causeFallDamage", at = @At("HEAD"), cancellable = true)
    private void mousecore$onFall(float fallDistance, float multiplier, DamageSource source, CallbackInfoReturnable<Boolean> cir) {
        if (mousecore$inModifiedFall || !MouseEventBus.hasListeners(MouseLivingFallEvent.class)) return;
        LivingEntity         self  = (LivingEntity) (Object) this;
        MouseLivingFallEvent event = MouseEventBus.post(new MouseLivingFallEvent(self, fallDistance, multiplier));
        if (event.isCanceled()) {
            cir.setReturnValue(false);
        } else if (event.getDistance() != fallDistance || event.getDamageMultiplier() != multiplier) {
            mousecore$inModifiedFall = true;
            try {
                cir.setReturnValue(self.causeFallDamage(event.getDistance(), event.getDamageMultiplier(), source));
            } finally {
                mousecore$inModifiedFall = false;
            }
        }
    }

    @Inject(method = "getExperienceReward", at = @At("RETURN"), cancellable = true)
    private void mousecore$onExperienceReward(CallbackInfoReturnable<Integer> cir) {
        if (!MouseEventBus.hasListeners(MouseLivingExperienceDropEvent.class)) return;
        LivingEntity self = (LivingEntity) (Object) this;
        MouseLivingExperienceDropEvent event = MouseEventBus.post(
                new MouseLivingExperienceDropEvent(self, lastHurtByPlayer, cir.getReturnValue())
        );
        if (event.isCanceled()) cir.setReturnValue(0);
        else cir.setReturnValue(event.getDroppedExperience());
    }

    @Inject(method = "dropAllDeathLoot", at = @At("HEAD"))
    private void mousecore$startDropCapture(DamageSource source, CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;
        boolean needCapture = self instanceof Player
                ? MouseEventBus.hasListeners(MousePlayerDropsEvent.class)
                : MouseEventBus.hasListeners(MouseLivingDropsEvent.class);
        if (needCapture) {
            mousecore$capturingDrops = true;
            FabricPlayerEvents.pushDropCapture();
        }
    }

    @Inject(method = "dropAllDeathLoot", at = @At("RETURN"))
    private void mousecore$finishDropCapture(DamageSource source, CallbackInfo ci) {
        if (!mousecore$capturingDrops) return;
        mousecore$capturingDrops = false;
        List<ItemEntity> drops = FabricPlayerEvents.popDropCapture();
        if (drops == null || drops.isEmpty()) return;

        LivingEntity self         = (LivingEntity) (Object) this;
        int          lootingLevel = source.getEntity() instanceof LivingEntity attacker ? EnchantmentHelper.getMobLooting(attacker) : 0;
        boolean      recentlyHit  = self.getKillCredit() instanceof Player;

        if (self instanceof Player player) {
            MousePlayerDropsEvent event = MouseEventBus.post(new MousePlayerDropsEvent(player, source, drops, lootingLevel, recentlyHit));
            if (!event.isCanceled()) {
                for (ItemEntity drop : drops) {
                    self.level().addFreshEntity(drop);
                }
            }
        } else {
            MouseLivingDropsEvent event = MouseEventBus.post(new MouseLivingDropsEvent(self, source, drops, lootingLevel, recentlyHit));
            if (!event.isCanceled()) {
                for (ItemEntity drop : drops) {
                    self.level().addFreshEntity(drop);
                }
            }
        }
    }
}