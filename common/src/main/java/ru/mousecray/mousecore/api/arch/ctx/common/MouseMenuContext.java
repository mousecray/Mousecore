/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.ctx.common;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

public interface MouseMenuContext {
    ResourceLocation id(String path);

    <T extends AbstractContainerMenu> MenuType<T> createMenu(ResourceLocation id, SimpleMenuFactory<T> factory);
    <T extends AbstractContainerMenu> MenuType<T> createExtendedMenu(ResourceLocation id, ExtendedMenuFactory<T> factory);

    boolean isRegistered(ResourceLocation id);
    boolean isRegistered(MenuType<?> instance);

    @FunctionalInterface
    interface SimpleMenuFactory<T extends AbstractContainerMenu> {
        T create(int containerId, Inventory playerInv);
    }

    @FunctionalInterface
    interface ExtendedMenuFactory<T extends AbstractContainerMenu> {
        T create(int containerId, Inventory playerInv, FriendlyByteBuf extraData);
    }
}