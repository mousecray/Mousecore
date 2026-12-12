/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.arch.utils;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import ru.mousecray.mousecore.api.arch.utils.SpriteParticleProvider;

import java.util.function.Supplier;

public record ParticleLazySpriteEntry<T extends ParticleOptions>(ParticleType<T> type, Supplier<SpriteParticleProvider<T>> supplier)
        implements ParticleEntry<T> {
    @Override public void register(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(type, sprites -> supplier.get().create(sprites));
    }
}
