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
import java.util.function.Consumer;

public final class ForgeRendererContext implements MouseRendererContext {
    private static final List<Consumer<EntityRenderersEvent.RegisterRenderers>> ACTIONS = new CopyOnWriteArrayList<>();

    public ForgeRendererContext(String modId) { }

    @Override
    public <T extends Entity> void createEntityRenderer(EntityType<T> type, EntityRendererProvider<T> factory) {
        ACTIONS.add(event -> event.registerEntityRenderer(type, factory));
    }

    @Override
    public <T extends BlockEntity> void createBlockEntityRenderer(BlockEntityType<T> type, BlockEntityRendererProvider<T> factory) {
        ACTIONS.add(event -> event.registerBlockEntityRenderer(type, factory));
    }

    public static void flush(EntityRenderersEvent.RegisterRenderers event) {
        for (var action : ACTIONS) action.accept(event);
        ACTIONS.clear();
    }
}