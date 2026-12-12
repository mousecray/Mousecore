/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.arch.utils;

import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

public record ScreenEntry<M extends AbstractContainerMenu, U extends Screen & MenuAccess<M>>(
        MenuType<? extends M> type, MenuScreens.ScreenConstructor<M, U> factory
) {
    public void register() { MenuScreens.register(type, factory); }
}
