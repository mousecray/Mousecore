/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.ctx.client;

import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

import java.util.function.Function;
import java.util.function.Supplier;

public interface MouseScreenContext {
    ResourceLocation id(String path);

    <M extends AbstractContainerMenu, U extends Screen & MenuAccess<M>> void createScreen(MenuType<? extends M> type, MenuScreens.ScreenConstructor<M, U> factory);
    void createScreen(ResourceLocation id, Supplier<Screen> factory);
    void createScreen(ResourceLocation id, Function<FriendlyByteBuf, Screen> factory);
}