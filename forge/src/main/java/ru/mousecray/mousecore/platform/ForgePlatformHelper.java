/*******************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 ******************************************************************************/

package ru.mousecray.mousecore.platform;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.loading.FMLLoader;
import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.server.ServerLifecycleHooks;
import ru.mousecray.mousecore.MousecoreForge;
import ru.mousecray.mousecore.api.arch.content.PassMobEffect;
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
import ru.mousecray.mousecore.arch.content.ForgePassMobEffect;
import ru.mousecray.mousecore.arch.ctx.client.ForgeParticleContext;
import ru.mousecray.mousecore.arch.ctx.client.ForgeRendererContext;
import ru.mousecray.mousecore.arch.ctx.client.ForgeScreenContext;
import ru.mousecray.mousecore.arch.ctx.common.*;
import ru.mousecray.mousecore.arch.ctx.server.ForgeCommandContext;
import ru.mousecray.mousecore.arch.ctx.server.ForgeServerLifecycleContext;
import ru.mousecray.mousecore.arch.net.ForgePacketSender;
import ru.mousecray.mousecore.core.arch.event.MouseEventContextImpl;
import ru.mousecray.mousecore.core.arch.load.MouseAutoRegister;
import ru.mousecray.mousecore.core.arch.load.MouseDamageContextImpl;
import ru.mousecray.mousecore.event.ForgeClientEvents;
import ru.mousecray.mousecore.event.ForgeModLifecycleEvents;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.Collection;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.Supplier;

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

    @Nonnull
    @Override
    public String getGameLocale() {
        if (isClientSide()) {
            String clientLang = ForgeClientExecutor.getLanguage();
            if (clientLang != null) return clientLang;
        }
        return Locale.getDefault().toString().toLowerCase(Locale.ROOT);
    }

    // ======================== CONTEXT FACTORIES ========================

    @Override public MouseBlockContext createBlockContext(String modId)             { return new ForgeBlockContext(modId, MousecoreForge.getModBus()); }
    @Override public MouseItemContext createItemContext(String modId)               { return new ForgeItemContext(modId, MousecoreForge.getModBus()); }
    @Override public MouseEntityContext createEntityContext(String modId)           { return new ForgeEntityContext(modId, MousecoreForge.getModBus()); }
    @Override public MouseSoundContext createSoundContext(String modId)             { return new ForgeSoundContext(modId, MousecoreForge.getModBus()); }
    @Override public MouseEffectContext createEffectContext(String modId)           { return new ForgeEffectContext(modId, MousecoreForge.getModBus()); }
    @Override public MouseCreativeTabContext createCreativeTabContext(String modId) { return new ForgeCreativeTabContext(modId, MousecoreForge.getModBus()); }
    @Override public MouseMenuContext createMenuContext(String modId)               { return new ForgeMenuContext(modId, MousecoreForge.getModBus()); }
    @Override public MouseDamageContext createDamageContext(String modId)           { return new MouseDamageContextImpl(modId); }
    @Override public MousePacketContext createPacketContext(String modId)           { return new ForgePacketContext(modId, packetSender); }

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

    @Override
    public PassMobEffect createPassMobEffect() {
        return new ForgePassMobEffect();
    }

    // ======================== REGISTRATION SCHEDULING ========================

    @Override public void registerBlocks(String modId, Supplier<MouseBlockLoader> s)             { ForgeModLifecycleEvents.queueBlocks(modId, s); }
    @Override public void registerItems(String modId, Supplier<MouseItemLoader> s)               { ForgeModLifecycleEvents.queueItems(modId, s); }
    @Override public void registerEntities(String modId, Supplier<MouseEntityLoader> s)          { ForgeModLifecycleEvents.queueEntities(modId, s); }
    @Override public void registerSounds(String modId, Supplier<MouseSoundLoader> s)             { ForgeModLifecycleEvents.queueSounds(modId, s); }
    @Override public void registerEffects(String modId, Supplier<MouseEffectLoader> s)           { ForgeModLifecycleEvents.queueEffects(modId, s); }
    @Override public void registerCreativeTabs(String modId, Supplier<MouseCreativeTabLoader> s) { ForgeModLifecycleEvents.queueTabs(modId, s); }
    @Override public void registerMenus(String modId, Supplier<MouseMenuLoader> s)               { ForgeModLifecycleEvents.queueMenus(modId, s); }

    @Override
    public void registerDamageTypes(String modId, Supplier<MouseDamageLoader> loaderSupplier) {
        MouseDamageLoader loader = loaderSupplier.get();
        if (loader != null) {
            MouseDamageContext ctx = createDamageContext(modId);
            loader.create(ctx);
            MouseAutoRegister.damageTypes(ctx, loader);
        }
    }

    @Override
    public void registerPackets(String modId, Supplier<MousePacketLoader> loaderSupplier) {
        MousePacketLoader loader = loaderSupplier.get();
        if (loader != null) {
            MousePacketContext ctx = createPacketContext(modId);
            loader.create(ctx);
            MouseAutoRegister.packets(ctx, loader);
        }
    }

    @Override
    public void registerRenderers(String modId, Supplier<MouseRendererLoader> loaderSupplier) {
        requireClient();
        ForgeClientEvents.queueRendererLoader(() -> {
            MouseRendererLoader loader = loaderSupplier.get();
            if (loader != null) loader.create(createRendererContext(modId));
        });
    }

    @Override
    public void registerScreens(String modId, Supplier<MouseScreenLoader> loaderSupplier) {
        requireClient();
        ForgeClientEvents.queueScreenLoader(() -> {
            MouseScreenLoader loader = loaderSupplier.get();
            if (loader != null) loader.create(createScreenContext(modId));
        });
    }

    @Override
    public void registerParticles(String modId, Supplier<MouseParticleLoader> loaderSupplier) {
        requireClient();
        ForgeClientEvents.queueParticleLoader(() -> {
            MouseParticleLoader loader = loaderSupplier.get();
            if (loader != null) loader.create(createParticleContext(modId));
        });
    }

    @Override
    public void registerCommands(String modId, Supplier<MouseCommandLoader> loaderSupplier) {
        MouseCommandLoader loader = loaderSupplier.get();
        if (loader != null) {
            loader.create(createCommandContext(modId));
        }
    }

    @Override
    public void registerServerLifecycle(String modId, Supplier<MouseServerLifecycleLoader> loaderSupplier) {
        MouseServerLifecycleLoader loader = loaderSupplier.get();
        if (loader != null) loader.create(createServerLifecycleContext(modId));
    }

    @Override
    public void openExtendedMenu(ServerPlayer player, MenuProvider provider, Consumer<FriendlyByteBuf> extraDataWriter) {
        NetworkHooks.openScreen(player, provider, extraDataWriter);
    }

    @Override
    public void openScreen(ResourceLocation id, @Nullable Consumer<FriendlyByteBuf> extraDataWriter) {
        requireClient();
        byte[] bytes = encodeExtraData(extraDataWriter);
        executeOnClient(() -> ForgeClientExecutor.openScreen(id, bytes));
    }

    private void requireClient() {
        if (!isClientSide()) throw new IllegalStateException("Client-only context/action requested on a dedicated server");
    }

    @Override
    public int getLootingLevel(LivingEntity target, @Nullable Entity killer, DamageSource cause) {
        return ForgeHooks.getLootingLevel(target, killer, cause);
    }

    @Override
    public boolean fireLivingDrops(LivingEntity entity, DamageSource cause, Collection<ItemEntity> drops, int lootingLevel, boolean recentlyHit) {
        return ForgeHooks.onLivingDrops(entity, cause, drops, lootingLevel, recentlyHit);
    }

    @Override
    public boolean isShiftDown() {
        return isClientSide() && ForgeClientExecutor.isShiftDown();
    }

    @Override
    public boolean isControlDown() {
        return isClientSide() && ForgeClientExecutor.isControlDown();
    }

    @Override
    public boolean isAltDown() {
        return isClientSide() && ForgeClientExecutor.isAltDown();
    }

    @Override
    public MouseTriggerContext createTriggerContext(String modId) {
        return new ForgeTriggerContext(modId);
    }

    @Override
    public void registerTriggers(String modId, Supplier<MouseTriggerLoader> loaderSupplier) {
        ForgeModLifecycleEvents.queueTriggers(modId, loaderSupplier);
    }

    @Override
    public MouseEventContext createEventContext(String modId) {
        return new MouseEventContextImpl(modId);
    }

    @Override
    public void registerEvents(String modId, Supplier<MouseEventLoader> loaderSupplier) {
        MouseEventLoader loader = loaderSupplier.get();
        if (loader != null) {
            loader.create(createEventContext(modId));
        }
    }
}