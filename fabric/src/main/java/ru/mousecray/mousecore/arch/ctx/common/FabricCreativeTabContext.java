/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.arch.ctx.common;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import ru.mousecray.mousecore.api.arch.content.MouseCreativeTab;
import ru.mousecray.mousecore.api.arch.ctx.common.MouseCreativeTabContext;
import ru.mousecray.mousecore.core.arch.content.MouseTabManager;
import ru.mousecray.mousecore.core.mixin.CreativeModeTabAccessor;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class FabricCreativeTabContext implements MouseCreativeTabContext {
    private final String                                  modId;
    private final Map<ResourceLocation, MouseCreativeTab> registered = new ConcurrentHashMap<>();

    public FabricCreativeTabContext(String modId) {
        this.modId = modId;
    }

    @Override
    public ResourceLocation id(String path) {
        return new ResourceLocation(modId, path);
    }

    @Override
    public <T extends MouseCreativeTab> T registerExisting(ResourceLocation id, T tab) {
        ((CreativeModeTabAccessor) tab).mousecore$setDisplayName(Component.translatable("itemGroup." + id.getNamespace() + "." + id.getPath()));
        registered.put(id, tab);
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, id, tab);
        MouseTabManager.trackTab(tab);
        return tab;
    }

    @Override
    public boolean isRegistered(ResourceLocation id) {
        return registered.containsKey(id);
    }

    @Override
    public boolean isRegistered(MouseCreativeTab instance) {
        return registered.containsValue(instance);
    }
}