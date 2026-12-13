/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.core.arch.content;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import ru.mousecray.mousecore.api.log.LogPrefixes;
import ru.mousecray.mousecore.core.Mousecore;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

public final class MouseClientScreens {
    private static final Map<ResourceLocation, Function<FriendlyByteBuf, Screen>> SCREENS = new ConcurrentHashMap<>();

    private MouseClientScreens() { }

    public static void register(ResourceLocation id, Function<FriendlyByteBuf, Screen> factory) {
        if (SCREENS.putIfAbsent(id, factory) != null) {
            Mousecore.getInstance().getLogger().atWarn()
                    .withPrefix(LogPrefixes.GUI)
                    .log("Duplicate plain screen registration for id: {0}", id);
        }
    }

    public static void open(ResourceLocation id, FriendlyByteBuf data) {
        Function<FriendlyByteBuf, Screen> factory = SCREENS.get(id);
        if (factory == null) {
            Mousecore.getInstance().getLogger().atError()
                    .withPrefix(LogPrefixes.GUI)
                    .log("Attempted to open unregistered plain screen: {0}", id);
            return;
        }
        Screen screen = factory.apply(data);
        Minecraft.getInstance().setScreen(screen);
    }
}