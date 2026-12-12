/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.platform;

import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.MinecraftServer;
import org.jetbrains.annotations.NotNull;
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
import ru.mousecray.mousecore.arch.ctx.client.FabricParticleContext;
import ru.mousecray.mousecore.arch.ctx.client.FabricRendererContext;
import ru.mousecray.mousecore.arch.ctx.client.FabricScreenContext;
import ru.mousecray.mousecore.arch.ctx.common.FabricBlockContext;
import ru.mousecray.mousecore.arch.ctx.common.FabricEntityContext;
import ru.mousecray.mousecore.arch.ctx.common.FabricItemContext;
import ru.mousecray.mousecore.arch.ctx.common.FabricPacketContext;
import ru.mousecray.mousecore.arch.ctx.server.FabricCommandContext;
import ru.mousecray.mousecore.arch.ctx.server.FabricServerLifecycleContext;
import ru.mousecray.mousecore.arch.net.FabricPacketSender;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.Locale;

public class FabricPlatformHelper extends PlatformHelper {
    private static volatile MinecraftServer    currentServer;
    private final           FabricPacketSender packetSender = new FabricPacketSender();

    public static void setCurrentServer(@Nullable MinecraftServer server) { currentServer = server; }

    @Override public String getPlatformName()                             { return "Fabric"; }
    @Override public boolean isModLoaded(String modId)                    { return FabricLoader.getInstance().isModLoaded(modId); }
    @Override public boolean isDevelopmentEnvironment()                   { return FabricLoader.getInstance().isDevelopmentEnvironment(); }
    @Override public boolean isClientSide()                               { return FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT; }
    @Override public boolean isServerRunning()                            { return currentServer != null; }
    @Override public boolean isOnClientThread()                           { return isClientSide() && FabricClientExecutor.isOnClientThread(); }

    @Override
    public boolean isOnServerThread() {
        MinecraftServer server = currentServer;
        return server != null && server.isSameThread();
    }

    @Override
    public boolean executeOnClient(Runnable task) {
        if (!isClientSide()) return false;
        return FabricClientExecutor.execute(task);
    }

    @Override
    public boolean executeOnServer(Runnable task) {
        MinecraftServer server = currentServer;
        if (server == null) return false;
        if (server.isSameThread()) task.run();
        else server.execute(task);
        return true;
    }

    @Nonnull @Override
    public @NotNull String getGameLocale() {
        if (isClientSide()) {
            String clientLang = FabricClientExecutor.getLanguage();
            if (clientLang != null) return clientLang;
        }
        return Locale.getDefault().toString().toLowerCase(Locale.ROOT);
    }

    @Override public MouseBlockContext createBlockContext(String modId)   { return new FabricBlockContext(modId); }
    @Override public MouseItemContext createItemContext(String modId)     { return new FabricItemContext(modId); }
    @Override public MouseEntityContext createEntityContext(String modId) { return new FabricEntityContext(modId); }
    @Override public MousePacketContext createPacketContext(String modId) { return new FabricPacketContext(modId, packetSender); }

    @Override
    public MouseRendererContext createRendererContext(String modId) {
        requireClient();
        return new FabricRendererContext(modId);
    }

    @Override
    public MouseScreenContext createScreenContext(String modId) {
        requireClient();
        return new FabricScreenContext(modId);
    }

    @Override
    public MouseParticleContext createParticleContext(String modId) {
        requireClient();
        return new FabricParticleContext(modId);
    }

    @Override public MouseCommandContext createCommandContext(String modId)                 { return new FabricCommandContext(modId); }
    @Override public MouseServerLifecycleContext createServerLifecycleContext(String modId) { return new FabricServerLifecycleContext(modId); }

    @Override public MousePacketSender getPacketSender()                                    { return packetSender; }

    private void requireClient() {
        if (!isClientSide()) throw new IllegalStateException("Client-only context requested on a dedicated server");
    }
}