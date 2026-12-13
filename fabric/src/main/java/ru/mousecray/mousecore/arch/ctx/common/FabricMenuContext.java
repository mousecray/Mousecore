/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.arch.ctx.common;

import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerType;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import ru.mousecray.mousecore.api.arch.ctx.common.MouseMenuContext;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class FabricMenuContext implements MouseMenuContext {
    private final String                             modId;
    private final Map<ResourceLocation, MenuType<?>> registered = new ConcurrentHashMap<>();

    public FabricMenuContext(String modId)            { this.modId = modId; }

    @Override public ResourceLocation id(String path) { return new ResourceLocation(modId, path); }

    @Override
    public <T extends AbstractContainerMenu> MenuType<T> createMenu(ResourceLocation id, SimpleMenuFactory<T> factory) {
        MenuType<T> type = new MenuType<>(factory::create, FeatureFlags.DEFAULT_FLAGS);
        registered.put(id, type);
        Registry.register(BuiltInRegistries.MENU, id, type);
        return type;
    }

    @Override
    public <T extends AbstractContainerMenu> MenuType<T> createExtendedMenu(ResourceLocation id, ExtendedMenuFactory<T> factory) {
        MenuType<T> type = new ExtendedScreenHandlerType<>(factory::create);
        registered.put(id, type);
        Registry.register(BuiltInRegistries.MENU, id, type);
        return type;
    }

    @Override public boolean isRegistered(ResourceLocation id)  { return registered.containsKey(id); }
    @Override public boolean isRegistered(MenuType<?> instance) { return registered.containsValue(instance); }
}