/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.event;

import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import ru.mousecray.mousecore.arch.ctx.client.ForgeParticleContext;
import ru.mousecray.mousecore.arch.ctx.client.ForgeRendererContext;
import ru.mousecray.mousecore.arch.ctx.client.ForgeScreenContext;
import ru.mousecray.mousecore.core.arch.load.MouseModelCollector;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public final class ForgeClientEvents {
    private static final List<Runnable> RENDERER_LOADERS = new CopyOnWriteArrayList<>();
    private static final List<Runnable> SCREEN_LOADERS   = new CopyOnWriteArrayList<>();
    private static final List<Runnable> PARTICLE_LOADERS = new CopyOnWriteArrayList<>();

    public static void queueRendererLoader(Runnable task) { RENDERER_LOADERS.add(task); }
    public static void queueScreenLoader(Runnable task)   { SCREEN_LOADERS.add(task); }
    public static void queueParticleLoader(Runnable task) { PARTICLE_LOADERS.add(task); }

    @SubscribeEvent
    public void onClientSetup(FMLClientSetupEvent event) {
        for (Runnable r : SCREEN_LOADERS) r.run();
        SCREEN_LOADERS.clear();
        ForgeScreenContext.flush(event);
    }

    @SubscribeEvent
    public void onRegisterEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        for (Runnable r : RENDERER_LOADERS) r.run();
        RENDERER_LOADERS.clear();
        ForgeRendererContext.flush(event);
    }

    @SubscribeEvent
    public void onRegisterParticleProviders(RegisterParticleProvidersEvent event) {
        for (Runnable r : PARTICLE_LOADERS) r.run();
        PARTICLE_LOADERS.clear();
        ForgeParticleContext.flush(event);
    }

    @SubscribeEvent
    public void onRegisterAdditionalModels(ModelEvent.RegisterAdditional event) {
        MouseModelCollector.collect(event::register, event::register);
    }
}