/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.arch.ctx.client;

import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import ru.mousecray.mousecore.api.arch.ctx.client.MouseParticleContext;
import ru.mousecray.mousecore.api.arch.utils.SpriteParticleProvider;

import java.util.function.Supplier;

public final class FabricParticleContext implements MouseParticleContext {
    public FabricParticleContext(String modId) { }

    @Override
    public <T extends ParticleOptions> void createParticleProvider(ParticleType<T> type, ParticleProvider<T> provider) {
        ParticleFactoryRegistry.getInstance().register(type, provider);
    }

    @Override
    public <T extends ParticleOptions> void createParticleProvider(ParticleType<T> type, SpriteParticleProvider<T> provider) {
        ParticleFactoryRegistry.getInstance().register(type, provider::create);
    }

    @Override
    public <T extends ParticleOptions> void createParticleProvider(ParticleType<T> type, Supplier<SpriteParticleProvider<T>> supplier) {
        ParticleFactoryRegistry.getInstance().register(type, sprites -> supplier.get().create(sprites));
    }
}