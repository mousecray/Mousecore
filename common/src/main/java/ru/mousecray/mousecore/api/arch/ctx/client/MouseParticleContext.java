/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.ctx.client;

import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import ru.mousecray.mousecore.api.arch.utils.SpriteParticleProvider;

import java.util.function.Supplier;

public interface MouseParticleContext {
    <T extends ParticleOptions> void createParticleProvider(ParticleType<T> type, ParticleProvider<T> provider);
    <T extends ParticleOptions> void createParticleProvider(ParticleType<T> type, SpriteParticleProvider<T> provider);
    <T extends ParticleOptions> void createParticleProvider(ParticleType<T> type, Supplier<SpriteParticleProvider<T>> provider);
}