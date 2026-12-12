/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.platform;

import net.minecraft.server.MinecraftServer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.loading.FMLLoader;
import net.minecraftforge.server.ServerLifecycleHooks;
import ru.mousecray.mousecore.MousecoreForge;
import ru.mousecray.mousecore.api.arch.ctx.client.MouseParticleContext;
import ru.mousecray.mousecore.api.arch.ctx.client.MouseRendererContext;
import ru.mousecray.mousecore.api.arch.ctx.client.MouseScreenContext;
import ru.mousecray.mousecore.api.arch.ctx.common.MouseBlockContext;
import ru.mousecray.mousecore.api.arch.ctx.common.MouseEntityContext;
import ru.mousecray.mousecore.api.arch.ctx.common.MouseItemContext;
import ru.mousecray.mousecore.api.arch.ctx.common.MousePacketContext;
import ru.mousecray.mousecore.api.arch.ctx.server.MouseCommandContext;
import ru.mousecray.mousecore.api.arch.ctx.server.MouseServerLifecycleContext;
import ru.mousecray.mousecore.api.arch.net.MousePacketSender;
import ru.mousecray.mousecore.api.platform.PlatformHelper;
import ru.mousecray.mousecore.arch.ctx.client.ForgeParticleContext;
import ru.mousecray.mousecore.arch.ctx.client.ForgeRendererContext;
import ru.mousecray.mousecore.arch.ctx.client.ForgeScreenContext;
import ru.mousecray.mousecore.arch.ctx.common.ForgeBlockContext;
import ru.mousecray.mousecore.arch.ctx.common.ForgeEntityContext;
import ru.mousecray.mousecore.arch.ctx.common.ForgeItemContext;
import ru.mousecray.mousecore.arch.ctx.common.ForgePacketContext;
import ru.mousecray.mousecore.arch.ctx.server.ForgeCommandContext;
import ru.mousecray.mousecore.arch.ctx.server.ForgeServerLifecycleContext;
import ru.mousecray.mousecore.arch.net.ForgePacketSender;

import javax.annotation.Nonnull;
import java.util.Locale;

public class ForgePlatformHelper extends PlatformHelper {
    private final ForgePacketSender packetSender = new ForgePacketSender();

    @Override public String getPlatformName()           { return "Forge"; }
    @Override public boolean isModLoaded(String modId)  { return ModList.get().isLoaded(modId); }
    @Override public boolean isDevelopmentEnvironment() { return !FMLLoader.isProduction(); }
    @Override public boolean isClientSide()             { return FMLEnvironment.dist == Dist.CLIENT; }
    @Override public boolean isServerRunning()          { return ServerLifecycleHooks.getCurrentServer() != null; }
    @Override public boolean isOnClientThread()         { return isClientSide() && ForgeClientExecutor.isOnClientThread(); }

    @Override
    public boolean isOnServerThread() {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        return server != null && server.isSameThread();
    }

    @Override
    public boolean executeOnClient(Runnable task) {
        if (!isClientSide()) return false;
        return ForgeClientExecutor.execute(task);
    }

    @Override
    public boolean executeOnServer(Runnable task) {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) return false;
        if (server.isSameThread()) task.run();
        else server.execute(task);
        return true;
    }

    @Nonnull @Override
    public String getGameLocale() {
        if (isClientSide()) {
            String clientLang = ForgeClientExecutor.getLanguage();
            if (clientLang != null) return clientLang;
        }
        return Locale.getDefault().toString().toLowerCase(Locale.ROOT);
    }

    @Override public MouseBlockContext createBlockContext(String modId) { return new ForgeBlockContext(modId, MousecoreForge.getModBus()); }
    @Override public MouseItemContext createItemContext(String modId)   { return new ForgeItemContext(modId, MousecoreForge.getModBus()); }
    @Override
    public MouseEntityContext createEntityContext(String modId) { return new ForgeEntityContext(modId, MousecoreForge.getModBus()); }
    @Override public MousePacketContext createPacketContext(String modId) { return new ForgePacketContext(modId, packetSender); }

    @Override
    public MouseRendererContext createRendererContext(String modId) {
        requireClient();
        return new ForgeRendererContext(modId);
    }

    @Override
    public MouseScreenContext createScreenContext(String modId) {
        requireClient();
        return new ForgeScreenContext(modId);
    }

    @Override
    public MouseParticleContext createParticleContext(String modId) {
        requireClient();
        return new ForgeParticleContext(modId);
    }

    @Override public MouseCommandContext createCommandContext(String modId)                 { return new ForgeCommandContext(modId); }
    @Override public MouseServerLifecycleContext createServerLifecycleContext(String modId) { return new ForgeServerLifecycleContext(modId); }

    @Override public MousePacketSender getPacketSender()                                    { return packetSender; }

    private void requireClient() {
        if (!isClientSide()) throw new IllegalStateException("Client-only context requested on a dedicated server");
    }
}
