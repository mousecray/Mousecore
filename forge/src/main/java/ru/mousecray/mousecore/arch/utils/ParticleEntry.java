/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.arch.utils;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;

public interface ParticleEntry<T extends ParticleOptions> {
    void register(RegisterParticleProvidersEvent event);
}
