/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.arch.utils;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.client.event.EntityRenderersEvent;

public record EntityEntry<T extends Entity>(EntityType<T> type, EntityRendererProvider<T> factory) {
    public void register(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(type, factory);
    }
}
