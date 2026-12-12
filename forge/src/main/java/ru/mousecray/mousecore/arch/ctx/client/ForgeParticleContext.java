/*******************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 ******************************************************************************/

package ru.mousecray.mousecore.arch.ctx.client;

import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import ru.mousecray.mousecore.api.arch.ctx.client.MouseParticleContext;
import ru.mousecray.mousecore.api.arch.utils.SpriteParticleProvider;
import ru.mousecray.mousecore.arch.utils.ParticleEntry;
import ru.mousecray.mousecore.arch.utils.ParticleLazySpriteEntry;
import ru.mousecray.mousecore.arch.utils.ParticlePlainEntry;
import ru.mousecray.mousecore.arch.utils.ParticleSpriteEntry;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Supplier;

public final class ForgeParticleContext implements MouseParticleContext {
    private static final List<ParticleEntry<?>> PROVIDERS = new CopyOnWriteArrayList<>();

    public ForgeParticleContext(String modId) { }

    @Override
    public <T extends ParticleOptions> void createParticleProvider(ParticleType<T> type, ParticleProvider<T> provider) {
        PROVIDERS.add(new ParticlePlainEntry<>(type, provider));
    }

    @Override
    public <T extends ParticleOptions> void createParticleProvider(ParticleType<T> type, SpriteParticleProvider<T> provider) {
        PROVIDERS.add(new ParticleSpriteEntry<>(type, provider));
    }

    @Override
    public <T extends ParticleOptions> void createParticleProvider(ParticleType<T> type, Supplier<SpriteParticleProvider<T>> provider) {
        PROVIDERS.add(new ParticleLazySpriteEntry<>(type, provider));
    }

    public static void flush(RegisterParticleProvidersEvent event) {
        for (ParticleEntry<?> e : PROVIDERS) e.register(event);
    }
}