/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.event.client.screen;

import net.minecraft.client.gui.screens.Screen;

import javax.annotation.Nullable;

public class MouseScreenOpeningEvent extends MouseScreenEvent {
    @Nullable private final Screen currentScreen;
    private                 Screen newScreen;

    public MouseScreenOpeningEvent(@Nullable Screen currentScreen, Screen newScreen) {
        super(newScreen);
        this.currentScreen = currentScreen;
        this.newScreen = newScreen;
    }

    @Override public boolean isCancelable()    { return true; }

    @Nullable public Screen getCurrentScreen() { return currentScreen; }
    public Screen getNewScreen()               { return newScreen; }
    public void setNewScreen(Screen newScreen) { this.newScreen = newScreen; }
}