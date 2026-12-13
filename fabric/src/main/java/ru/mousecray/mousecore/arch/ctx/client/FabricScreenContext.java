/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.arch.ctx.client;

import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import ru.mousecray.mousecore.api.arch.ctx.client.MouseScreenContext;
import ru.mousecray.mousecore.core.arch.content.MouseClientScreens;

import java.util.function.Function;
import java.util.function.Supplier;

public final class FabricScreenContext implements MouseScreenContext {
    private final String modId;

    public FabricScreenContext(String modId)          { this.modId = modId; }

    @Override public ResourceLocation id(String path) { return new ResourceLocation(modId, path); }

    @Override
    public <M extends AbstractContainerMenu, U extends Screen & MenuAccess<M>> void createScreen(
            MenuType<? extends M> type, MenuScreens.ScreenConstructor<M, U> factory) {
        MenuScreens.register(type, factory);
    }

    @Override
    public void createScreen(ResourceLocation id, Supplier<Screen> factory) {
        MouseClientScreens.register(id, buf -> factory.get());
    }

    @Override
    public void createScreen(ResourceLocation id, Function<FriendlyByteBuf, Screen> factory) {
        MouseClientScreens.register(id, factory);
    }
}