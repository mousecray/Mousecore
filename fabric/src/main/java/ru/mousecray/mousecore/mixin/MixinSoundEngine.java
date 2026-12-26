/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.mixin;

import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.mousecray.mousecore.api.arch.event.MouseEventBus;
import ru.mousecray.mousecore.api.arch.event.client.sound.MousePlaySoundEvent;

@Mixin(SoundEngine.class)
public abstract class MixinSoundEngine {
    @Unique private boolean mousecore$inModifiedPlay;

    @Inject(method = "play", at = @At("HEAD"), cancellable = true)
    private void mousecore$onPlay(SoundInstance sound, CallbackInfo ci) {
        if (mousecore$inModifiedPlay || sound == null || !MouseEventBus.hasListeners(MousePlaySoundEvent.class)) return;
        SoundEngine         self  = (SoundEngine) (Object) this;
        MousePlaySoundEvent event = MouseEventBus.post(new MousePlaySoundEvent(self, sound.getLocation().getPath(), sound));
        if (event.getSound() == null) ci.cancel();
        else if (event.getSound() != sound) {
            mousecore$inModifiedPlay = true;
            try {
                self.play(event.getSound());
            } finally {
                mousecore$inModifiedPlay = false;
            }
            ci.cancel();
        }
    }
}