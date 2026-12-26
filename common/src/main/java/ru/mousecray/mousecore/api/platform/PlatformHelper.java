/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.platform;

import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import ru.mousecray.mousecore.api.arch.content.PassMobEffect;
import ru.mousecray.mousecore.api.arch.content.builtin.MousePackets;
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
import ru.mousecray.mousecore.api.arch.net.builtin.OpenClientScreenPacket;
import ru.mousecray.mousecore.api.config.utils.ConfigLang;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.Collection;
import java.util.ServiceLoader;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Platform abstraction helper providing information about the current runtime environment
 * and utilities for scheduling work on the client or server main threads.
 *
 * <p>Implementations of this interface are provided per platform (e.g., Fabric, Forge, NeoForge)
 * and bridge the gap between the mod and platform-specific APIs. All methods are intended to be
 * safe to call from any thread unless explicitly stated otherwise.</p>
 */
public abstract class PlatformHelper {
    @Nullable
    private static final PlatformHelper INSTANCE = ServiceLoader
            .load(PlatformHelper.class, PlatformHelper.class.getClassLoader())
            .findFirst()
            .orElse(null);

    protected PlatformHelper() { }

    public static PlatformHelper getInstance() {
        if (INSTANCE == null) {
            throw new IllegalStateException(
                    """
                            ===============================================================
                            [Mousecore API] Critical error: PlatformHelper implementation is missing!
                            Neither 'mousecore-fabric' nor 'mousecore-forge' platform service was loaded.
                            Please, verify your mod installation, META-INF/services registration contact the author.
                            ==============================================================="""
            );
        }
        return INSTANCE;
    }

    /**
     * Returns the human-readable name of the underlying mod loader / platform
     * (for example, {@code "fabric"}, {@code "forge"}, {@code "neoforge"}).
     *
     * @return the platform name; never {@code null}
     */
    public abstract String getPlatformName();

    /**
     * Checks whether a mod with the given identifier is currently loaded.
     *
     * @param modId the mod identifier to test; must not be {@code null}
     * @return {@code true} if the mod is loaded, {@code false} otherwise
     */
    public abstract boolean isModLoaded(String modId);

    /**
     * Indicates whether the game is currently running in a development environment
     * (for example, launched directly from an IDE or a Gradle run task).
     *
     * @return {@code true} if running in a development environment, {@code false} otherwise
     */
    public abstract boolean isDevelopmentEnvironment();

    /**
     * Returns a short textual description of the current environment
     * ({@code "development"} or {@code "production"}), derived from
     * {@link #isDevelopmentEnvironment()}.
     *
     * @return the environment name; never {@code null}
     */
    public String getEnvironmentName() { return isDevelopmentEnvironment() ? "development" : "production"; }

    /**
     * Indicates whether the current JVM is a physical client
     * (i.e., not a dedicated server).
     *
     * @return {@code true} on a physical client, {@code false} on a dedicated server
     */
    public abstract boolean isClientSide();

    /**
     * Indicates whether a logical server is currently running in this JVM.
     * This is {@code true} both for a dedicated server and for the integrated
     * server used in single-player.
     *
     * @return {@code true} if a logical server is running, {@code false} otherwise
     */
    public abstract boolean isServerRunning();

    /**
     * Indicates whether the calling thread is the main client thread
     * (the render thread).
     *
     * @return {@code true} if called from the client main thread, {@code false} otherwise
     */
    public abstract boolean isOnClientThread();

    /**
     * Indicates whether the calling thread is the main server thread.
     *
     * @return {@code true} if called from the server main thread, {@code false} otherwise
     */
    public abstract boolean isOnServerThread();

    /**
     * Executes the given task on the client main thread.
     *
     * <p>If the calling thread is already the client main thread, the task is
     * executed immediately. Otherwise, the task is scheduled for execution via
     * the client's task queue (e.g., {@code Minecraft.execute}).</p>
     *
     * @param task the task to run on the client main thread; must not be {@code null}
     * @return {@code true} if the task was executed or successfully scheduled;
     * {@code false} if the client is unavailable and the task could not be submitted
     */
    public abstract boolean executeOnClient(Runnable task);

    /**
     * Executes the given task on the server main thread.
     *
     * <p>If the calling thread is already the server main thread, the task is
     * executed immediately. Otherwise, the task is scheduled for execution via
     * the server's task queue (e.g., {@code server.execute}).</p>
     *
     * @param task the task to run on the server main thread; must not be {@code null}
     * @return {@code true} if the task was executed or successfully scheduled;
     * {@code false} if no server is currently running and the task could not be submitted
     */
    public abstract boolean executeOnServer(Runnable task);

    /**
     * Returns the current game locale code (for example, {@code "ru_ru"} or {@code "en_us"}).
     *
     * <p>On a client, this returns the language selected in the game settings.
     * On a server, this returns the system locale.</p>
     *
     * @return the current game locale code; never {@code null}
     */
    @Nonnull public abstract String getGameLocale();

    /**
     * Returns the current game language as a {@link ConfigLang} MouseSideTarget.
     *
     * <p>Resolves the result of {@link #getGameLocale()} into the corresponding
     * {@code ConfigLang} constant via {@link ConfigLang#fromMinecraftCode(String)}.</p>
     *
     * @return the current game language; never {@code null}
     * @see #getGameLocale()
     */
    @Nonnull public ConfigLang getGameLanguage() { return ConfigLang.fromMinecraftCode(getGameLocale()); }

    /**
     * Creates a platform-specific block registration context for the given mod.
     *
     * <p>The returned context is the <em>only</em> supported way to register blocks
     * and their associated {@link net.minecraft.world.item.BlockItem}s through
     * Mousecore. Callers must not retain the returned context beyond the
     * registration phase; on Forge it is bound to the mod event bus, on Fabric
     * to the current {@code onInitialize} phase, and both become invalid once
     * that phase ends.</p>
     *
     * <p>On Forge the implementation lazily resolves the mod event bus via
     * {@code FMLJavaModLoadingContext.get().getModEventBus()} and registers two
     * {@code DeferredRegister}s (blocks and items) against it. Actual registry
     * population therefore happens asynchronously inside {@code RegisterEvent};
     * suppliers passed to the context may be invoked at any later point during
     * that event, but not before createBlockContext(String) returns.</p>
     *
     * <p>On Fabric the implementation writes directly to {@code Registries.BLOCK}
     * and {@code Registries.ITEM}. All {@code create*} calls on the returned
     * context take addEffect immediately and must happen before registry freeze.</p>
     *
     * <p>Multiple calls with the same {@code modId} produce independent contexts;
     * memoization of block suppliers is scoped to a single context instance.
     * A mod is expected to create its block context exactly once, typically
     * from {@link ru.mousecray.mousecore.api.arch.MousecoreMod} during
     * construction.</p>
     *
     * @param modId the mod identifier, used as the {@code namespace} of every
     *              {@link net.minecraft.resources.ResourceLocation} produced by
     *              {@link MouseBlockContext#id(String)}; must not be {@code null} or empty
     * @return a fresh, mutable block context bound to the given mod; never {@code null}
     * @throws IllegalStateException if called before the platform has reached its
     *                               mod-construction phase, or — on Forge — if the
     *                               mod event bus cannot be resolved
     * @see MouseBlockContext
     */
    public abstract MouseBlockContext createBlockContext(String modId);

    /**
     * Creates a platform-specific item registration context for the given mod.
     *
     * <p>Mirrors {@link #createBlockContext(String)} for plain
     * {@link net.minecraft.world.item.Item}s that are not
     * {@link net.minecraft.world.item.BlockItem}s. Block items are normally
     * created through {@link MouseBlockContext#createBlockAndItem} so that the
     * block instance is shared between the block registry and the item
     * registry; use this context only for items with no associated block.</p>
     *
     * @param modId the mod identifier; must not be {@code null} or empty
     * @return a fresh, mutable item context bound to the given mod; never {@code null}
     * @throws IllegalStateException see {@link #createBlockContext(String)}
     * @see MouseItemContext
     */
    public abstract MouseItemContext createItemContext(String modId);

    /**
     * Creates a platform-specific entity-type registration context for the given mod.
     *
     * <p>The context registers {@link net.minecraft.world.entity.EntityType}s
     * only. Renderer registration is a separate concern handled through
     * {@link #createRendererContext(String)}; the split reflects the platform's
     * own separation between common registry and client-only registration.</p>
     *
     * @param modId the mod identifier; must not be {@code null} or empty
     * @return a fresh, mutable entity context bound to the given mod; never {@code null}
     * @throws IllegalStateException see {@link #createBlockContext(String)}
     * @see MouseEntityContext
     */
    public abstract MouseEntityContext createEntityContext(String modId);

    /**
     * Creates a platform-independent network-packet registration context for
     * the given mod.
     *
     * <p>The context is valid on both physical sides. On Forge it is backed by
     * a {@code SimpleChannel} created eagerly; on Fabric by
     * {@code ClientPlayNetworking} and {@code ServerPlayNetworking}, with the
     * clientbound half silently ignored on a dedicated server. The same
     * {@link net.minecraft.resources.ResourceLocation} may be used for both
     * directions; the two registrations are independent on every platform.</p>
     *
     * <p>Handlers registered through the returned context run on the target
     * side's main thread. Forge uses {@code NetworkEvent.Context.enqueueWork},
     * Fabric dispatches through the platform's packet executor.</p>
     *
     * @param modId the mod identifier; must not be {@code null} or empty
     * @return a fresh, mutable packet context bound to the given mod; never {@code null}
     * @throws IllegalStateException if called before the platform has reached its
     *                               mod-construction phase
     * @see MousePacketContext
     */
    public abstract MousePacketContext createPacketContext(String modId);

    /**
     * Creates a client-only renderer registration context for the given mod.
     *
     * <p>On Forge the returned context is backed by the
     * {@code EntityRenderersEvent.RegisterRenderers} instance captured from
     * {@code FMLClientSetupEvent}; calling the context before that event has
     * fired is supported — registrations are queued and flushed when the event
     * arrives. On Fabric the context writes through
     * {@code EntityRendererRegistry} and {@code BlockEntityRendererRegistry}
     * eagerly and may be used for the entire {@code onInitializeClient} phase.</p>
     *
     * @param modId the mod identifier; must not be {@code null} or empty
     * @return a fresh renderer context bound to the given mod; never {@code null}
     * @throws IllegalStateException if {@link #isClientSide()} is {@code false}
     * @see MouseRendererContext
     */
    public abstract MouseRendererContext createRendererContext(String modId);

    /**
     * Creates a client-only menu-screen registration context for the given mod.
     *
     * <p>Lifecycle, threading and error behavior follow
     * {@link #createRendererContext(String)}.</p>
     *
     * @param modId the mod identifier; must not be {@code null} or empty
     * @return a fresh screen context bound to the given mod; never {@code null}
     * @throws IllegalStateException if {@link #isClientSide()} is {@code false}
     * @see MouseScreenContext
     */
    public abstract MouseScreenContext createScreenContext(String modId);

    /**
     * Creates a client-only particle-provider registration context for the
     * given mod.
     *
     * <p>Lifecycle, threading and error behavior follow
     * {@link #createRendererContext(String)}.</p>
     *
     * @param modId the mod identifier; must not be {@code null} or empty
     * @return a fresh particle context bound to the given mod; never {@code null}
     * @throws IllegalStateException if {@link #isClientSide()} is {@code false}
     * @see MouseParticleContext
     */
    public abstract MouseParticleContext createParticleContext(String modId);

    /**
     * Creates a command-registration context for the given mod.
     *
     * <p>The context is valid on both physical sides. On Forge it is backed by
     * {@code RegisterCommandsEvent}; on Fabric by
     * {@code CommandRegistrationCallback.EVENT}. Registrations are queued by
     * the platform context and flushed when the platform's command-registration
     * event fires, so mod code does not need to know the difference.</p>
     *
     * <p>On a dedicated server the context is used for the server's command
     * dispatcher. On a physical client the same context serves the integrated
     * server; if no integrated server is ever started, the queued commands are
     * simply never flushed.</p>
     *
     * @param modId the mod identifier; must not be {@code null} or empty
     * @return a fresh command context bound to the given mod; never {@code null}
     * @see MouseCommandContext
     */
    public abstract MouseCommandContext createCommandContext(String modId);

    /**
     * Creates a server-lifecycle context for the given mod.
     *
     * <p>The context is valid on both physical sides. Callbacks fire whenever
     * a logical server starts or stops in this JVM, including the integrated
     * server in single-player; they may therefore be invoked more than once
     * per process. On Forge callbacks are backed by
     * {@code ServerAboutToStartEvent}, {@code ServerStartedEvent},
     * {@code ServerStoppingEvent} and {@code ServerStoppedEvent}; on Fabric
     * by {@code ServerLifecycleEvents.SERVER_STARTING}, {@code SERVER_STARTED},
     * {@code SERVER_STOPPING} and {@code SERVER_STOPPED}.</p>
     *
     * <p>All callbacks run on the server main thread and must not block.</p>
     *
     * @param modId the mod identifier; must not be {@code null} or empty
     * @return a fresh server-lifecycle context bound to the given mod; never {@code null}
     * @see MouseServerLifecycleContext
     */
    public abstract MouseServerLifecycleContext createServerLifecycleContext(String modId);

    /**
     * Returns the runtime packet sender for this platform.
     *
     * <p>Unlike the contexts returned by the {@code create*} methods on this
     * class, the sender is a long-lived singleton that remains valid for the
     * entire lifetime of the process. It is safe to retain the returned
     * reference in static fields.</p>
     *
     * <p>The sender is available as soon as the platform has been initialised
     * via the ServiceLoader, which happens on the first call to
     * {@link #getInstance()}. Mods may therefore obtain it from their
     * {@code MousecoreMod} constructor without ordering concerns.</p>
     *
     * @return the platform packet sender; never {@code null}
     * @see MousePacketSender
     */
    public abstract MousePacketSender getPacketSender();

    /**
     * Creates a platform-specific sound-event registration context for the given mod.
     *
     * <p>Mirrors {@link #createBlockContext(String)} for {@link net.minecraft.sounds.SoundEvent}s.
     * On Forge the returned context is backed by {@code DeferredRegister} when created outside
     * {@code RegisterEvent}; on Fabric it writes directly to {@code BuiltInRegistries.SOUND_EVENT}.</p>
     *
     * @param modId the mod identifier; must not be {@code null} or empty
     * @return a fresh, mutable sound context bound to the given mod; never {@code null}
     * @throws IllegalStateException if called before the platform has reached its mod-construction phase
     * @see MouseSoundContext
     */
    public abstract MouseSoundContext createSoundContext(String modId);

    /**
     * Creates a platform-specific mob-addEffect and potion registration context for the given mod.
     *
     * <p>Supports registering both {@link net.minecraft.world.effect.MobEffect}s and
     * {@link net.minecraft.world.item.alchemy.Potion}s through a single context. On Forge,
     * potions are automatically routed to the {@code POTIONS} registry phase while effects go
     * to {@code MOB_EFFECTS}.</p>
     *
     * @param modId the mod identifier; must not be {@code null} or empty
     * @return a fresh, mutable addEffect context bound to the given mod; never {@code null}
     * @throws IllegalStateException if called before the platform has reached its mod-construction phase
     * @see MouseEffectContext
     */
    public abstract MouseEffectContext createEffectContext(String modId);

    /**
     * Creates a platform-specific creative-mode tab registration context for the given mod.
     *
     * <p>On Fabric, tab builders are backed by {@code FabricItemGroup.builder()}; on Forge,
     * by {@code CreativeModeTab.builder()}. Both assign a default translatable title derived
     * from the tab's {@link net.minecraft.resources.ResourceLocation} unless overridden.</p>
     *
     * @param modId the mod identifier; must not be {@code null} or empty
     * @return a fresh, mutable creative-tab context bound to the given mod; never {@code null}
     * @throws IllegalStateException if called before the platform has reached its mod-construction phase
     * @see MouseCreativeTabContext
     */
    public abstract MouseCreativeTabContext createCreativeTabContext(String modId);

    /**
     * Creates a platform-specific container-menu registration context for the given mod.
     *
     * <p>Supports both standard vanilla {@link net.minecraft.world.inventory.MenuType}s and
     * extended menu types carrying extra {@link net.minecraft.network.FriendlyByteBuf} opening
     * data via Forge's {@code IForgeMenuType} and Fabric's {@code ExtendedScreenHandlerType}.</p>
     *
     * @param modId the mod identifier; must not be {@code null} or empty
     * @return a fresh, mutable menu context bound to the given mod; never {@code null}
     * @throws IllegalStateException if called before the platform has reached its mod-construction phase
     * @see MouseMenuContext
     */
    public abstract MouseMenuContext createMenuContext(String modId);

    /**
     * Creates a damage-type registration context for the given mod.
     *
     * <p>Because {@link net.minecraft.world.damagesource.DamageType}s are data-driven in
     * Minecraft 1.20.1, this context binds instances to their corresponding
     * {@link net.minecraft.resources.ResourceKey}s for use with
     * {@link ru.mousecray.mousecore.api.arch.utils.MouseDamageSources}, falling back to
     * direct holders when no datapack JSON entry is present.</p>
     *
     * @param modId the mod identifier; must not be {@code null} or empty
     * @return a fresh damage context bound to the given mod; never {@code null}
     * @see MouseDamageContext
     */
    public abstract MouseDamageContext createDamageContext(String modId);

    /**
     * Schedules or immediately executes block registration for the given mod.
     *
     * <p>On Forge, the {@code loaderSupplier} is invoked lazily inside {@code RegisterEvent}
     * for {@code ForgeRegistries.Keys.BLOCKS} when the block registry is unfrozen, ensuring
     * static final {@link net.minecraft.world.level.block.Block} fields initialize safely.
     * On Fabric, the loader is invoked immediately during mod initialization. After
     * {@link MouseBlockLoader#create(MouseBlockContext)} completes,
     * {@link ru.mousecray.mousecore.core.arch.load.MouseAutoRegister#blocks} is executed.</p>
     *
     * @param modId          the mod identifier; must not be {@code null} or empty
     * @param loaderSupplier supplier providing the block loader, or {@code null} if unused; must not be {@code null}
     */
    public abstract void registerBlocks(String modId, Supplier<MouseBlockLoader> loaderSupplier);

    /**
     * Schedules or immediately executes item registration for the given mod.
     *
     * <p>On Forge, runs inside {@code RegisterEvent} for {@code ForgeRegistries.Keys.ITEMS}
     * after any pending block items have been registered. On Fabric, runs immediately.
     * Automatically triggers {@link ru.mousecray.mousecore.core.arch.load.MouseAutoRegister#items}.</p>
     *
     * @param modId          the mod identifier; must not be {@code null} or empty
     * @param loaderSupplier supplier providing the item loader, or {@code null} if unused; must not be {@code null}
     */
    public abstract void registerItems(String modId, Supplier<MouseItemLoader> loaderSupplier);

    /**
     * Schedules or immediately executes entity-type registration for the given mod.
     *
     * <p>On Forge, runs inside {@code RegisterEvent} for {@code ForgeRegistries.Keys.ENTITY_TYPES}.
     * On Fabric, runs immediately. Automatically triggers
     * {@link ru.mousecray.mousecore.core.arch.load.MouseAutoRegister#entities}.</p>
     *
     * @param modId          the mod identifier; must not be {@code null} or empty
     * @param loaderSupplier supplier providing the entity loader, or {@code null} if unused; must not be {@code null}
     */
    public abstract void registerEntities(String modId, Supplier<MouseEntityLoader> loaderSupplier);

    /**
     * Schedules or immediately executes sound-event registration for the given mod.
     *
     * <p>On Forge, runs inside {@code RegisterEvent} for {@code ForgeRegistries.Keys.SOUND_EVENTS}.
     * On Fabric, runs immediately. Automatically triggers
     * {@link ru.mousecray.mousecore.core.arch.load.MouseAutoRegister#sounds}.</p>
     *
     * @param modId          the mod identifier; must not be {@code null} or empty
     * @param loaderSupplier supplier providing the sound loader, or {@code null} if unused; must not be {@code null}
     */
    public abstract void registerSounds(String modId, Supplier<MouseSoundLoader> loaderSupplier);

    /**
     * Schedules or immediately executes mob-addEffect and potion registration for the given mod.
     *
     * <p>On Forge, runs inside {@code RegisterEvent} for {@code ForgeRegistries.Keys.MOB_EFFECTS}
     * and queues associated potions for {@code ForgeRegistries.Keys.POTIONS}. On Fabric, runs
     * immediately. Automatically triggers
     * {@link ru.mousecray.mousecore.core.arch.load.MouseAutoRegister#effects}.</p>
     *
     * @param modId          the mod identifier; must not be {@code null} or empty
     * @param loaderSupplier supplier providing the addEffect loader, or {@code null} if unused; must not be {@code null}
     */
    public abstract void registerEffects(String modId, Supplier<MouseEffectLoader> loaderSupplier);

    /**
     * Schedules or immediately executes creative-mode tab registration for the given mod.
     *
     * <p>On Forge, runs inside {@code RegisterEvent} for {@code Registries.CREATIVE_MODE_TAB}.
     * On Fabric, runs immediately. Automatically triggers
     * {@link ru.mousecray.mousecore.core.arch.load.MouseAutoRegister#creativeTabs}.</p>
     *
     * @param modId          the mod identifier; must not be {@code null} or empty
     * @param loaderSupplier supplier providing the creative-tab loader, or {@code null} if unused; must not be {@code null}
     */
    public abstract void registerCreativeTabs(String modId, Supplier<MouseCreativeTabLoader> loaderSupplier);

    /**
     * Schedules or immediately executes container-menu registration for the given mod.
     *
     * <p>On Forge, runs inside {@code RegisterEvent} for {@code ForgeRegistries.Keys.MENU_TYPES}.
     * On Fabric, runs immediately.</p>
     *
     * @param modId          the mod identifier; must not be {@code null} or empty
     * @param loaderSupplier supplier providing the menu loader, or {@code null} if unused; must not be {@code null}
     */
    public abstract void registerMenus(String modId, Supplier<MouseMenuLoader> loaderSupplier);

    /**
     * Registers network packets for the given mod using the platform's packet context.
     *
     * @param modId          the mod identifier; must not be {@code null} or empty
     * @param loaderSupplier supplier providing the packet loader, or {@code null} if unused; must not be {@code null}
     */
    public abstract void registerPackets(String modId, Supplier<MousePacketLoader> loaderSupplier);

    /**
     * Schedules or executes client-only entity and block-entity renderer registration.
     *
     * <p>On Forge, the {@code loaderSupplier} is invoked during
     * {@code EntityRenderersEvent.RegisterRenderers}. On Fabric, it is deferred until
     * {@code ClientModInitializer#onInitializeClient} (or executed immediately if client
     * initialization has already occurred).</p>
     *
     * @param modId          the mod identifier; must not be {@code null} or empty
     * @param loaderSupplier supplier providing the renderer loader, or {@code null} if unused; must not be {@code null}
     * @throws IllegalStateException if {@link #isClientSide()} is {@code false}
     */
    public abstract void registerRenderers(String modId, Supplier<MouseRendererLoader> loaderSupplier);

    /**
     * Schedules or executes client-only menu-screen registration.
     *
     * <p>On Forge, the {@code loaderSupplier} is invoked during {@code FMLClientSetupEvent}.
     * On Fabric, it is deferred until {@code ClientModInitializer#onInitializeClient}.</p>
     *
     * @param modId          the mod identifier; must not be {@code null} or empty
     * @param loaderSupplier supplier providing the screen loader, or {@code null} if unused; must not be {@code null}
     * @throws IllegalStateException if {@link #isClientSide()} is {@code false}
     */
    public abstract void registerScreens(String modId, Supplier<MouseScreenLoader> loaderSupplier);

    /**
     * Schedules or executes client-only particle-provider registration.
     *
     * <p>On Forge, the {@code loaderSupplier} is invoked during
     * {@code RegisterParticleProvidersEvent}. On Fabric, it is deferred until
     * {@code ClientModInitializer#onInitializeClient}.</p>
     *
     * @param modId          the mod identifier; must not be {@code null} or empty
     * @param loaderSupplier supplier providing the particle loader, or {@code null} if unused; must not be {@code null}
     * @throws IllegalStateException if {@link #isClientSide()} is {@code false}
     */
    public abstract void registerParticles(String modId, Supplier<MouseParticleLoader> loaderSupplier);

    /**
     * Registers server/common Brigadier commands for the given mod.
     *
     * @param modId          the mod identifier; must not be {@code null} or empty
     * @param loaderSupplier supplier providing the command loader, or {@code null} if unused; must not be {@code null}
     */
    public abstract void registerCommands(String modId, Supplier<MouseCommandLoader> loaderSupplier);

    /**
     * Registers server lifecycle callbacks for the given mod.
     *
     * @param modId          the mod identifier; must not be {@code null} or empty
     * @param loaderSupplier supplier providing the server-lifecycle loader, or {@code null} if unused; must not be {@code null}
     */
    public abstract void registerServerLifecycle(String modId, Supplier<MouseServerLifecycleLoader> loaderSupplier);

    /**
     * Opens an extended container menu for the specified server player, writing additional
     * initialization data into the network buffer transmitted to the client.
     *
     * <p>On Forge, delegates to {@code NetworkHooks.openScreen}; on Fabric, wraps the
     * {@link net.minecraft.world.MenuProvider} in an {@code ExtendedScreenHandlerFactory}.</p>
     *
     * @param player          the server player for whom the menu is being opened; must not be {@code null}
     * @param provider        the menu provider creating the server-side container; must not be {@code null}
     * @param extraDataWriter callback that writes custom data to the buffer passed to the client menu factory; must not be {@code null}
     */
    public abstract void openExtendedMenu(ServerPlayer player, MenuProvider provider, Consumer<FriendlyByteBuf> extraDataWriter);

    /**
     * Creates a platform-appropriate instance of the built-in no-op {@link PassMobEffect}.
     *
     * <p>On Forge, the returned instance provides {@code IClientMobEffectExtensions} to ensure
     * it remains hidden in both the inventory and HUD even if forcefully applied.</p>
     *
     * @return a new {@link PassMobEffect} instance; never {@code null}
     */
    public PassMobEffect createPassMobEffect() { return new PassMobEffect(); }

    /**
     * Registers damage types and binds them to {@link ru.mousecray.mousecore.api.arch.utils.MouseDamageSources}
     * for the given mod.
     *
     * <p>Executes {@link MouseDamageLoader#create(MouseDamageContext)} followed by automatic
     * field registration. Safe to invoke during mod construction on all platforms because
     * {@link net.minecraft.world.damagesource.DamageType} instances do not access frozen
     * registries upon construction.</p>
     *
     * @param modId          the mod identifier; must not be {@code null} or empty
     * @param loaderSupplier supplier providing the damage loader, or {@code null} if unused; must not be {@code null}
     */
    public abstract void registerDamageTypes(String modId, Supplier<MouseDamageLoader> loaderSupplier);

    /**
     * Opens a registered plain (non-container) screen on the client side.
     *
     * <p>The screen must have been previously registered via
     * {@link MouseScreenContext#createScreen(ResourceLocation, java.util.function.Supplier)} or
     * {@link MouseScreenContext#createScreen(ResourceLocation, java.util.function.Function)}.
     * Safe to invoke from common code within a client-side check ({@code level.isClientSide()}),
     * without referencing any client-only classes.</p>
     *
     * @param id the screen identifier; must not be {@code null}
     * @throws IllegalStateException if called on a dedicated server
     */
    public void openScreen(ResourceLocation id) { openScreen(id, null); }

    /**
     * Opens a registered plain (non-container) screen on the client side, writing custom
     * initialization arguments into a buffer passed to the screen factory.
     *
     * <p>If called from a non-main thread, execution is automatically scheduled onto the
     * client main thread via {@link #executeOnClient(Runnable)}.</p>
     *
     * @param id              the screen identifier; must not be {@code null}
     * @param extraDataWriter optional callback writing opening data into the buffer, or {@code null}
     * @throws IllegalStateException if called on a dedicated server
     */
    public abstract void openScreen(ResourceLocation id, @Nullable Consumer<FriendlyByteBuf> extraDataWriter);

    /**
     * Instructs the specified player's client to open a registered plain (non-container) screen.
     *
     * <p>Transmits {@link MousePackets#OPEN_CLIENT_SCREEN} to {@code player}.</p>
     *
     * @param player the target server player; must not be {@code null}
     * @param id     the screen identifier; must not be {@code null}
     */
    public void openClientScreen(ServerPlayer player, ResourceLocation id) { openClientScreen(player, id, null); }

    /**
     * Instructs the specified player's client to open a registered plain (non-container) screen,
     * transmitting custom initialization data inside a {@link FriendlyByteBuf}.
     *
     * @param player          the target server player; must not be {@code null}
     * @param id              the screen identifier; must not be {@code null}
     * @param extraDataWriter optional callback writing opening data into the buffer, or {@code null}
     */
    public void openClientScreen(ServerPlayer player, ResourceLocation id, @Nullable Consumer<FriendlyByteBuf> extraDataWriter) {
        byte[] bytes = encodeExtraData(extraDataWriter);
        MousePackets.OPEN_CLIENT_SCREEN.sendToPlayer(player, new OpenClientScreenPacket(id, bytes));
    }

    protected static byte[] encodeExtraData(@Nullable Consumer<FriendlyByteBuf> extraDataWriter) {
        if (extraDataWriter == null) return new byte[0];
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        try {
            extraDataWriter.accept(buf);
            byte[] bytes = new byte[buf.readableBytes()];
            buf.readBytes(bytes);
            return bytes;
        } finally {
            buf.release();
        }
    }

    /**
     * Resolves the effective Looting enchantment level for an entity drop calculation.
     * <p>
     * Platform implementations should delegate to their loader-specific hook if available
     * (such as {@code ForgeHooks.getLootingLevel} on Forge) or fall back to vanilla
     * {@link net.minecraft.world.item.enchantment.EnchantmentHelper#getMobLooting} when the
     * killer is a {@link LivingEntity}.
     *
     * @param target the living entity from which drops are being generated
     * @param killer the entity responsible for killing or damaging the target, or {@code null} if none
     * @param cause  the damage source that triggered the drop
     * @return the effective looting enchantment level ({@code 0} or greater)
     */
    public abstract int getLootingLevel(LivingEntity target, @Nullable Entity killer, DamageSource cause);

    /**
     * Fires the platform-specific living entity drops hook before collected item entities are
     * spawned into the world.
     * <p>
     * On Forge, this invokes {@code ForgeHooks.onLivingDrops}, allowing listeners to inspect,
     * modify, or cancel the drop list. On platforms without an equivalent cancelable drops
     * event, implementations should return {@code false}.
     *
     * @param entity       the living entity dropping the items
     * @param cause        the damage source associated with the drop
     * @param drops        the mutable collection of {@link ItemEntity} drops to be spawned
     * @param lootingLevel the effective looting level applied to this drop
     * @param recentlyHit  {@code true} if the entity was recently hit by a player
     * @return {@code true} if the drop was canceled by a platform listener and the items
     * should not be spawned, {@code false} otherwise
     */
    public abstract boolean fireLivingDrops(LivingEntity entity, DamageSource cause, Collection<ItemEntity> drops, int lootingLevel, boolean recentlyHit);

    /**
     * Checks whether the Shift modifier key is currently held down on the client side.
     * <p>
     * On physical or logical dedicated servers, this method always returns {@code false}.
     * On physical clients, it safely delegates to the client screen state without risking
     * classloading errors on headless environments.
     *
     * @return {@code true} if running on the client and the Shift key is pressed, {@code false} otherwise
     */
    public boolean isShiftDown() { return false; }

    /**
     * Checks whether the Control (or Command on macOS) modifier key is currently held down on the client side.
     * <p>
     * On physical or logical dedicated servers, this method always returns {@code false}.
     * On physical clients, it safely delegates to the client screen state without risking
     * classloading errors on headless environments.
     *
     * @return {@code true} if running on the client and the Control key is pressed, {@code false} otherwise
     */
    public boolean isControlDown() { return false; }

    /**
     * Checks whether the Alt modifier key is currently held down on the client side.
     * <p>
     * On physical or logical dedicated servers, this method always returns {@code false}.
     * On physical clients, it safely delegates to the client screen state without risking
     * classloading errors on headless environments.
     *
     * @return {@code true} if running on the client and the Alt key is pressed, {@code false} otherwise
     */
    public boolean isAltDown() { return false; }

    /**
     * Creates a platform-specific advancement criterion trigger registration context for the given mod.
     *
     * @param modId the mod identifier used as the namespace for registered trigger IDs
     * @return a new {@link ru.mousecray.mousecore.api.arch.ctx.common.MouseTriggerContext}
     */
    public abstract MouseTriggerContext createTriggerContext(String modId);

    /**
     * Schedules or immediately executes advancement criterion trigger registration for the given mod.
     *
     * @param modId          the mod identifier
     * @param loaderSupplier supplier producing the trigger loader, or returning {@code null} if unused
     */
    public abstract void registerTriggers(String modId, Supplier<MouseTriggerLoader> loaderSupplier);

    /**
     * Creates a cross-platform gameplay event registration context for the given mod.
     *
     * @param modId the mod identifier
     * @return a new {@link ru.mousecray.mousecore.api.arch.ctx.common.MouseEventContext}
     */
    public abstract MouseEventContext createEventContext(String modId);

    /**
     * Registers gameplay event listeners provided by the given mod's event loader.
     *
     * @param modId          the mod identifier
     * @param loaderSupplier supplier producing the event loader, or returning {@code null} if unused
     */
    public abstract void registerEvents(String modId, Supplier<MouseEventLoader> loaderSupplier);
}