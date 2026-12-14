/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.arch.ctx.common;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegisterEvent;
import ru.mousecray.mousecore.api.arch.content.MouseCreativeTab;
import ru.mousecray.mousecore.api.arch.ctx.common.MouseCreativeTabContext;
import ru.mousecray.mousecore.core.arch.content.MouseTabManager;
import ru.mousecray.mousecore.core.mixin.CreativeModeTabAccessor;

import javax.annotation.Nullable;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

public final class ForgeCreativeTabContext implements MouseCreativeTabContext {
    private final String                                 modId;
    @Nullable
    private final RegisterEvent                          event;
    @Nullable
    private final DeferredRegister<CreativeModeTab>      fallback;
    private final Map<ResourceLocation, CreativeModeTab> registered = new ConcurrentHashMap<>();

    public ForgeCreativeTabContext(String modId, @Nullable RegisterEvent event) {
        this.modId = modId;
        this.event = event;
        fallback = null;
    }

    public ForgeCreativeTabContext(String modId, IEventBus modBus) {
        this.modId = modId;
        event = null;
        fallback = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, modId);
        fallback.register(modBus);
    }

    @Override
    public ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(modId, path);
    }

    @Override
    public CreativeModeTab createTab(ResourceLocation id, Consumer<CreativeModeTab.Builder> configurator) {
        CreativeModeTab.Builder builder = CreativeModeTab.builder();
        builder.title(Component.translatable("itemGroup." + id.getNamespace() + "." + id.getPath()));
        configurator.accept(builder);
        CreativeModeTab tab = builder.build();
        registered.put(id, tab);
        if (event != null) event.register(Registries.CREATIVE_MODE_TAB, id, () -> tab);
        else if (fallback != null) fallback.register(id.getPath(), () -> tab);
        MouseTabManager.trackTab(tab);
        return tab;
    }

    @Override
    public <T extends MouseCreativeTab> T registerExisting(ResourceLocation id, T tab) {
        ((CreativeModeTabAccessor) tab).mousecore$setDisplayName(Component.translatable("itemGroup." + id.getNamespace() + "." + id.getPath()));
        registered.put(id, tab);
        if (event != null) event.register(Registries.CREATIVE_MODE_TAB, id, () -> tab);
        else if (fallback != null) fallback.register(id.getPath(), () -> tab);
        MouseTabManager.trackTab(tab);
        return tab;
    }

    @Override
    public boolean isRegistered(ResourceLocation id) {
        return registered.containsKey(id);
    }

    @Override
    public boolean isRegistered(CreativeModeTab instance) {
        return registered.containsValue(instance);
    }
}