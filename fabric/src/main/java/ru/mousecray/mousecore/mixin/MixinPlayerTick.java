/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.mixin;

import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.mousecray.mousecore.api.arch.event.MouseEventBus;
import ru.mousecray.mousecore.api.arch.event.entity.player.MousePlayerTickEvent;

@Mixin(Player.class)
public abstract class MixinPlayerTick {
    @Inject(method = "tick", at = @At("HEAD"))
    private void mousecore$onTickStart(CallbackInfo ci) {
        if (MouseEventBus.hasListeners(MousePlayerTickEvent.class)) {
            MouseEventBus.post(new MousePlayerTickEvent((Player) (Object) this, MousePlayerTickEvent.Phase.START));
        }
    }

    @Inject(method = "tick", at = @At("RETURN"))
    private void mousecore$onTickEnd(CallbackInfo ci) {
        if (MouseEventBus.hasListeners(MousePlayerTickEvent.class)) {
            MouseEventBus.post(new MousePlayerTickEvent((Player) (Object) this, MousePlayerTickEvent.Phase.END));
        }
    }
}