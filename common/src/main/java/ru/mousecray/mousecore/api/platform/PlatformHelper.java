/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.platform;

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
import ru.mousecray.mousecore.api.config.utils.ConfigLang;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.ServiceLoader;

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
     * context take effect immediately and must happen before registry freeze.</p>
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
}