/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.arch.ctx.client;

import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.client.event.EntityRenderersEvent;
import ru.mousecray.mousecore.api.arch.ctx.client.MouseRendererContext;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public final class ForgeRendererContext implements MouseRendererContext {
    private static final List<EntityEntry<?>>      ENTITY_RENDERERS = new CopyOnWriteArrayList<>();
    private static final List<BlockEntityEntry<?>> BE_RENDERERS     = new CopyOnWriteArrayList<>();

    public ForgeRendererContext(String modId) { }

    @Override
    public <T extends Entity> void createEntityRenderer(EntityType<T> type, EntityRendererProvider<T> factory) {
        ENTITY_RENDERERS.add(new EntityEntry<>(type, factory));
    }

    @Override
    public <T extends BlockEntity> void createBlockEntityRenderer(BlockEntityType<T> type, BlockEntityRendererProvider<T> factory) {
        BE_RENDERERS.add(new BlockEntityEntry<>(type, factory));
    }

    static void flush(EntityRenderersEvent.RegisterRenderers event) {
        for (EntityEntry<?> e : ENTITY_RENDERERS) e.register(event);
        for (BlockEntityEntry<?> e : BE_RENDERERS) e.register(event);
    }

    private record EntityEntry<T extends Entity>(EntityType<T> type, EntityRendererProvider<T> factory) {
        void register(EntityRenderersEvent.RegisterRenderers event) {
            event.registerEntityRenderer(type, factory);
        }
    }

    private record BlockEntityEntry<T extends BlockEntity>(BlockEntityType<T> type, BlockEntityRendererProvider<T> factory) {
        void register(EntityRenderersEvent.RegisterRenderers event) {
            event.registerBlockEntityRenderer(type, factory);
        }
    }
}