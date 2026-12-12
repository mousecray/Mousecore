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

public final class ForgeClientEvents {
    @SubscribeEvent
    public void onClientSetup(FMLClientSetupEvent event) {
        ForgeScreenContext.flush(event);
    }

    @SubscribeEvent
    public void onRegisterEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        ForgeRendererContext.flush(event);
    }

    @SubscribeEvent
    public void onRegisterParticleProviders(RegisterParticleProvidersEvent event) {
        ForgeParticleContext.flush(event);
    }

    @SubscribeEvent
    public void onRegisterAdditionalModels(ModelEvent.RegisterAdditional event) {
        MouseModelCollector.collect(event::register, event::register);
    }
}