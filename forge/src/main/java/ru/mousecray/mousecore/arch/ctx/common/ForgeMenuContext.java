/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.arch.ctx.common;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegisterEvent;
import ru.mousecray.mousecore.api.arch.ctx.common.MouseMenuContext;

import javax.annotation.Nullable;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class ForgeMenuContext implements MouseMenuContext {
    private final           String                             modId;
    @Nullable private final RegisterEvent                      event;
    @Nullable private final DeferredRegister<MenuType<?>>      fallback;
    private final           Map<ResourceLocation, MenuType<?>> registered = new ConcurrentHashMap<>();

    public ForgeMenuContext(String modId, @Nullable RegisterEvent event) {
        this.modId = modId;
        this.event = event;
        fallback = null;
    }

    public ForgeMenuContext(String modId, IEventBus modBus) {
        this.modId = modId;
        event = null;
        fallback = DeferredRegister.create(ForgeRegistries.MENU_TYPES, modId);
        fallback.register(modBus);
    }

    @Override public ResourceLocation id(String path) { return ResourceLocation.fromNamespaceAndPath(modId, path); }

    @Override
    public <T extends AbstractContainerMenu> MenuType<T> createMenu(ResourceLocation id, SimpleMenuFactory<T> factory) {
        MenuType<T> type = new MenuType<>(factory::create, FeatureFlags.DEFAULT_FLAGS);
        registerType(id, type);
        return type;
    }

    @Override
    public <T extends AbstractContainerMenu> MenuType<T> createExtendedMenu(ResourceLocation id, ExtendedMenuFactory<T> factory) {
        MenuType<T> type = IForgeMenuType.create(factory::create);
        registerType(id, type);
        return type;
    }

    private void registerType(ResourceLocation id, MenuType<?> type) {
        registered.put(id, type);
        if (event != null) event.register(ForgeRegistries.Keys.MENU_TYPES, id, () -> type);
        else if (fallback != null) fallback.register(id.getPath(), () -> type);
    }

    @Override public boolean isRegistered(ResourceLocation id)  { return registered.containsKey(id); }
    @Override public boolean isRegistered(MenuType<?> instance) { return registered.containsValue(instance); }
}