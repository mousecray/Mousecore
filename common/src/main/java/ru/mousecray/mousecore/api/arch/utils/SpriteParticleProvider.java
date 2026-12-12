/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.utils;

import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.ParticleOptions;

/**
 * Sprite-aware particle provider factory.
 *
 * <p>Mirrors {@link ParticleProvider} but adds a {@link SpriteSet}
 * argument, allowing implementations to pick a sprite per-particle. This
 * is a Mousecore-local type rather than a re-export of the vanilla
 * interface because Forge and Fabric name the same concept differently;
 * platform-specific contexts adapt it.</p>
 *
 * @param <T> the particle options type
 */
@FunctionalInterface
public
interface SpriteParticleProvider<T extends ParticleOptions> {
    ParticleProvider<T> create(SpriteSet sprites);
}
