/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.arch.utils;

import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;

public record ParticlePlainEntry<T extends ParticleOptions>(ParticleType<T> type, ParticleProvider<T> provider) implements ParticleEntry<T> {
    @Override public void register(RegisterParticleProvidersEvent event) { event.registerSpecial(type, provider); }
}
