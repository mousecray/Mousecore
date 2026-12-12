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

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Supplier;

public final class ForgeParticleContext implements MouseParticleContext {
    private static final List<ParticleEntry<?>> PROVIDERS = new CopyOnWriteArrayList<>();

    public ForgeParticleContext(String modId) { }

    @Override
    public <T extends ParticleOptions> void createParticleProvider(ParticleType<T> type, ParticleProvider<T> provider) {
        PROVIDERS.add(new PlainEntry<>(type, provider));
    }

    @Override
    public <T extends ParticleOptions> void createParticleProvider(ParticleType<T> type, SpriteParticleProvider<T> provider) {
        PROVIDERS.add(new SpriteEntry<>(type, provider));
    }

    @Override
    public <T extends ParticleOptions> void createParticleProvider(ParticleType<T> type, Supplier<SpriteParticleProvider<T>> provider) {
        PROVIDERS.add(new LazySpriteEntry<>(type, provider));
    }

    public static void flush(RegisterParticleProvidersEvent event) {
        for (ParticleEntry<?> e : PROVIDERS) e.register(event);
    }

    private interface ParticleEntry<T extends ParticleOptions> {
        void register(RegisterParticleProvidersEvent event);
    }

    private record PlainEntry<T extends ParticleOptions>(ParticleType<T> type, ParticleProvider<T> provider) implements ParticleEntry<T> {
        @Override public void register(RegisterParticleProvidersEvent event) { event.registerSpecial(type, provider); }
    }

    private record SpriteEntry<T extends ParticleOptions>(ParticleType<T> type, SpriteParticleProvider<T> provider) implements ParticleEntry<T> {
        @Override public void register(RegisterParticleProvidersEvent event) {
            event.registerSpriteSet(type, provider::create);
        }
    }

    private record LazySpriteEntry<T extends ParticleOptions>(ParticleType<T> type, Supplier<SpriteParticleProvider<T>> supplier) implements ParticleEntry<T> {
        @Override public void register(RegisterParticleProvidersEvent event) {
            event.registerSpriteSet(type, sprites -> supplier.get().create(sprites));
        }
    }
}