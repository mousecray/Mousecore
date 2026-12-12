/*******************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 ******************************************************************************/

package ru.mousecray.mousecore.arch.ctx.client;

import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import ru.mousecray.mousecore.api.arch.ctx.client.MouseScreenContext;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public final class ForgeScreenContext implements MouseScreenContext {
    private static final List<ScreenEntry<?, ?>> SCREENS = new CopyOnWriteArrayList<>();

    public ForgeScreenContext(String modId) { }

    @Override
    public <M extends AbstractContainerMenu, U extends Screen & MenuAccess<M>> void createScreen(
            MenuType<? extends M> type, MenuScreens.ScreenConstructor<M, U> factory) {
        SCREENS.add(new ScreenEntry<>(type, factory));
    }

    public static void flush(FMLClientSetupEvent event) {
        event.enqueueWork(() -> { for (ScreenEntry<?, ?> e : SCREENS) e.register(); });
    }

    private record ScreenEntry<M extends AbstractContainerMenu, U extends Screen & MenuAccess<M>>(
            MenuType<? extends M> type, MenuScreens.ScreenConstructor<M, U> factory
    ) {
        void register() { MenuScreens.register(type, factory); }
    }
}