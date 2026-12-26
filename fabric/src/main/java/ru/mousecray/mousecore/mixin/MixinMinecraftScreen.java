/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.mousecray.mousecore.api.arch.event.MouseEventBus;
import ru.mousecray.mousecore.api.arch.event.client.screen.MouseScreenOpeningEvent;

import javax.annotation.Nullable;

@Mixin(Minecraft.class)
public abstract class MixinMinecraftScreen {
    @Shadow @Nullable public Screen screen;
    @Shadow public abstract void setScreen(@Nullable Screen guiScreen);

    @Unique private boolean mousecore$inRedirectedSetScreen;

    @Inject(method = "setScreen", at = @At("HEAD"), cancellable = true)
    private void mousecore$onSetScreen(@Nullable Screen guiScreen, CallbackInfo ci) {
        if (mousecore$inRedirectedSetScreen || guiScreen == null) return;
        if (!MouseEventBus.hasListeners(MouseScreenOpeningEvent.class)) return;

        MouseScreenOpeningEvent event = MouseEventBus.post(new MouseScreenOpeningEvent(screen, guiScreen));
        if (event.isCanceled()) ci.cancel();
        else if (event.getNewScreen() != guiScreen) {
            mousecore$inRedirectedSetScreen = true;
            try {
                setScreen(event.getNewScreen());
            } finally {
                mousecore$inRedirectedSetScreen = false;
            }
            ci.cancel();
        }
    }
}