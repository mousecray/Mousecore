/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.arch.utils;

import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.client.event.EntityRenderersEvent;

public record BlockEntityEntry<T extends BlockEntity>(BlockEntityType<T> type, BlockEntityRendererProvider<T> factory) {
    public void register(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(type, factory);
    }
}
