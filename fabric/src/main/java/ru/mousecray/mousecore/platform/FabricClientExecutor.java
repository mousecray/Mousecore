/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.platform;

import io.netty.buffer.Unpooled;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import ru.mousecray.mousecore.core.arch.content.MouseClientScreens;

final class FabricClientExecutor {
    @SuppressWarnings("ConstantValue")
    static boolean isOnClientThread() {
        Minecraft mc = Minecraft.getInstance();
        return mc != null && mc.isSameThread();
    }

    @SuppressWarnings("ConstantValue")
    static boolean execute(Runnable task) {
        Minecraft mc = Minecraft.getInstance();
        if (mc == null) return false;
        if (mc.isSameThread()) task.run();
        else mc.execute(task);
        return true;
    }

    @SuppressWarnings("ConstantValue")
    static String getLanguage() {
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.getLanguageManager() == null) return null;
        return mc.getLanguageManager().getSelected();
    }

    static void openScreen(ResourceLocation id, byte[] bytes) {
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.wrappedBuffer(bytes));
        try { MouseClientScreens.open(id, buf); } finally { buf.release(); }
    }

    static boolean isShiftDown()   { return Screen.hasShiftDown(); }
    static boolean isControlDown() { return Screen.hasControlDown(); }
    static boolean isAltDown()     { return Screen.hasAltDown(); }
}