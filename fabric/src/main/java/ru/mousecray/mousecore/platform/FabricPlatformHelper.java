/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.platform;

import net.fabricmc.api.EnvType;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerFactory;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.jetbrains.annotations.NotNull;
import ru.mousecray.mousecore.api.arch.ctx.client.MouseParticleContext;
import ru.mousecray.mousecore.api.arch.ctx.client.MouseRendererContext;
import ru.mousecray.mousecore.api.arch.ctx.client.MouseScreenContext;
import ru.mousecray.mousecore.api.arch.ctx.common.*;
import ru.mousecray.mousecore.api.arch.ctx.server.MouseCommandContext;
import ru.mousecray.mousecore.api.arch.ctx.server.MouseServerLifecycleContext;
import ru.mousecray.mousecore.api.arch.loader.client.MouseParticleLoader;
import ru.mousecray.mousecore.api.arch.loader.client.MouseRendererLoader;
import ru.mousecray.mousecore.api.arch.loader.client.MouseScreenLoader;
import ru.mousecray.mousecore.api.arch.loader.common.*;
import ru.mousecray.mousecore.api.arch.loader.server.MouseCommandLoader;
import ru.mousecray.mousecore.api.arch.loader.server.MouseServerLifecycleLoader;
import ru.mousecray.mousecore.api.arch.net.MousePacketSender;
import ru.mousecray.mousecore.api.platform.PlatformHelper;
import ru.mousecray.mousecore.arch.ctx.client.FabricParticleContext;
import ru.mousecray.mousecore.arch.ctx.client.FabricRendererContext;
import ru.mousecray.mousecore.arch.ctx.client.FabricScreenContext;
import ru.mousecray.mousecore.arch.ctx.common.*;
import ru.mousecray.mousecore.arch.ctx.server.FabricCommandContext;
import ru.mousecray.mousecore.arch.ctx.server.FabricServerLifecycleContext;
import ru.mousecray.mousecore.arch.net.FabricPacketSender;
import ru.mousecray.mousecore.core.arch.load.MouseAutoRegister;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class FabricPlatformHelper extends PlatformHelper {
    private static volatile MinecraftServer    currentServer;
    private final           FabricPacketSender packetSender      = new FabricPacketSender();
    private static final    List<Runnable>     CLIENT_INIT_TASKS = new CopyOnWriteArrayList<>();
    private static volatile boolean            clientInitialized = false;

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

    @Override
    public void registerBlocks(String modId, Supplier<MouseBlockLoader> loaderSupplier) {
        MouseBlockLoader loader = loaderSupplier.get();
        if (loader != null) {
            MouseBlockContext ctx = createBlockContext(modId);
            loader.create(ctx);
            MouseAutoRegister.blocks(ctx, loader);
        }
    }

    @Override
    public void registerItems(String modId, Supplier<MouseItemLoader> loaderSupplier) {
        MouseItemLoader loader = loaderSupplier.get();
        if (loader != null) {
            MouseItemContext ctx = createItemContext(modId);
            loader.create(ctx);
            MouseAutoRegister.items(ctx, loader);
        }
    }

    @Override
    public void registerEntities(String modId, Supplier<MouseEntityLoader> loaderSupplier) {
        MouseEntityLoader loader = loaderSupplier.get();
        if (loader != null) {
            MouseEntityContext ctx = createEntityContext(modId);
            loader.create(ctx);
            MouseAutoRegister.entities(ctx, loader);
        }
    }

    @Override public MouseSoundContext createSoundContext(String modId)             { return new FabricSoundContext(modId); }
    @Override public MouseEffectContext createEffectContext(String modId)           { return new FabricEffectContext(modId); }
    @Override public MouseCreativeTabContext createCreativeTabContext(String modId) { return new FabricCreativeTabContext(modId); }
    @Override public MouseMenuContext createMenuContext(String modId)               { return new FabricMenuContext(modId); }

    @Override
    public void registerSounds(String modId, Supplier<MouseSoundLoader> loaderSupplier) {
        MouseSoundLoader loader = loaderSupplier.get();
        if (loader != null) {
            MouseSoundContext ctx = createSoundContext(modId);
            loader.create(ctx);
            MouseAutoRegister.sounds(ctx, loader);
        }
    }

    @Override
    public void registerEffects(String modId, Supplier<MouseEffectLoader> loaderSupplier) {
        MouseEffectLoader loader = loaderSupplier.get();
        if (loader != null) {
            MouseEffectContext ctx = createEffectContext(modId);
            loader.create(ctx);
            MouseAutoRegister.effects(ctx, loader);
        }
    }

    @Override
    public void registerCreativeTabs(String modId, Supplier<MouseCreativeTabLoader> loaderSupplier) {
        MouseCreativeTabLoader loader = loaderSupplier.get();
        if (loader != null) {
            MouseCreativeTabContext ctx = createCreativeTabContext(modId);
            loader.create(ctx);
            MouseAutoRegister.creativeTabs(ctx, loader);
        }
    }

    @Override
    public void registerMenus(String modId, Supplier<MouseMenuLoader> loaderSupplier) {
        MouseMenuLoader loader = loaderSupplier.get();
        if (loader != null) {
            loader.create(createMenuContext(modId));
        }
    }

    @Override
    public void openExtendedMenu(ServerPlayer player, MenuProvider provider, Consumer<FriendlyByteBuf> extraDataWriter) {
        player.openMenu(new ExtendedScreenHandlerFactory() {
            @Override public void writeScreenOpeningData(ServerPlayer p, FriendlyByteBuf buf) { extraDataWriter.accept(buf); }
            @Nonnull @Override public Component getDisplayName()                              { return provider.getDisplayName(); }

            @Nullable @Override
            public AbstractContainerMenu createMenu(int syncId, @Nonnull Inventory inv, Player p) { return provider.createMenu(syncId, inv, p); }
        });
    }

    public static void flushClientInitTasks() {
        clientInitialized = true;
        for (Runnable task : CLIENT_INIT_TASKS) task.run();
        CLIENT_INIT_TASKS.clear();
    }

    private void runOnClientInit(Runnable task) {
        requireClient();
        if (clientInitialized) task.run();
        else CLIENT_INIT_TASKS.add(task);
    }

    @Override
    public void registerPackets(String modId, Supplier<MousePacketLoader> s) {
        var loader = s.get();
        if (loader != null) loader.create(createPacketContext(modId));
    }

    @Override
    public void registerRenderers(String modId, Supplier<MouseRendererLoader> s) {
        runOnClientInit(() -> {
            var loader = s.get();
            if (loader != null) loader.create(createRendererContext(modId));
        });
    }

    @Override
    public void registerScreens(String modId, Supplier<MouseScreenLoader> s) {
        runOnClientInit(() -> {
            var loader = s.get();
            if (loader != null) loader.create(createScreenContext(modId));
        });
    }

    @Override
    public void registerParticles(String modId, Supplier<MouseParticleLoader> s) {
        runOnClientInit(() -> {
            var loader = s.get();
            if (loader != null) loader.create(createParticleContext(modId));
        });
    }

    @Override
    public void registerCommands(String modId, Supplier<MouseCommandLoader> s) {
        var loader = s.get();
        if (loader != null) loader.create(createCommandContext(modId));
    }

    @Override
    public void registerServerLifecycle(String modId, Supplier<MouseServerLifecycleLoader> s) {
        var loader = s.get();
        if (loader != null) loader.create(createServerLifecycleContext(modId));
    }
}