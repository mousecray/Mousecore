/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.ctx.common;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import ru.mousecray.mousecore.api.arch.content.MouseCreativeTab;

import java.util.function.Consumer;

public interface MouseCreativeTabContext {
    ResourceLocation id(String path);

    CreativeModeTab createTab(ResourceLocation id, Consumer<CreativeModeTab.Builder> configurator);

    <T extends MouseCreativeTab> T registerExisting(ResourceLocation id, T tab);

    default <T extends MouseCreativeTab> T registerExisting(String path, T tab) { return registerExisting(id(path), tab); }

    boolean isRegistered(ResourceLocation id);
    boolean isRegistered(CreativeModeTab instance);
}