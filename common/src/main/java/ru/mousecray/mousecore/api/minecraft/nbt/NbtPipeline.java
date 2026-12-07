/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.minecraft.nbt;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.function.Function;

/**
 * Base class for domain-specific NBT wrappers backed by an {@link NbtProcessor}.
 *
 * @param <T> the bound target type
 */
public abstract class NbtPipeline<T> {
    protected final NbtProcessor<T> handle;

    protected NbtPipeline(NbtProcessor<T> handle) {
        this.handle = handle;
    }

    public NbtProcessor<T> handle() { return handle; }
    public boolean exists()         { return handle.exists(); }
    public void removeAll()         { handle.removeScope(); }
    public void cleanupIfEmpty()    { handle.cleanupIfEmpty(); }

    /**
     * Type-safe factory binding an {@link NbtBox} and {@link NbtTarget} to a {@link NbtPipeline}.
     */
    public static final class Type<T, P extends NbtPipeline<T>> {
        private final NbtBox                       scope;
        private final NbtTarget<T>                 target;
        private final Function<NbtProcessor<T>, P> factory;

        private Type(NbtBox scope, NbtTarget<T> target, Function<NbtProcessor<T>, P> factory) {
            this.scope = scope;
            this.target = target;
            this.factory = factory;
        }

        public static <T, P extends NbtPipeline<T>> Type<T, P> of(NbtBox scope, NbtTarget<T> target, Function<NbtProcessor<T>, P> factory) {
            return new Type<>(scope, target, factory);
        }

        public static <P extends NbtPipeline<ItemStack>> Type<ItemStack, P> forItemStack(NbtBox scope, Function<NbtProcessor<ItemStack>, P> factory) {
            return of(scope, NbtTarget.ITEM_STACK, factory);
        }

        public static <P extends NbtPipeline<Player>> Type<Player, P> forPlayer(NbtBox scope, Function<NbtProcessor<Player>, P> factory) {
            return of(scope, NbtTarget.PLAYER, factory);
        }

        public static <P extends NbtPipeline<Entity>> Type<Entity, P> forEntity(NbtBox scope, Function<NbtProcessor<Entity>, P> factory) {
            return of(scope, NbtTarget.ENTITY, factory);
        }

        public static <P extends NbtPipeline<BlockEntity>> Type<BlockEntity, P> forBlockEntity(NbtBox scope, Function<NbtProcessor<BlockEntity>, P> factory) {
            return of(scope, NbtTarget.BLOCK_ENTITY, factory);
        }

        public P of(T targetObject) { return factory.apply(scope.on(targetObject, target)); }

        public static <P extends NbtPipeline<ItemStack>> Type<ItemStack, P> forItemStack(NbtSupermodBox mod, Function<NbtProcessor<ItemStack>, P> factory) {
            return forItemStack(mod.defaultScope(), factory);
        }

        public static <P extends NbtPipeline<Player>> Type<Player, P> forPlayer(NbtSupermodBox mod, Function<NbtProcessor<Player>, P> factory) {
            return forPlayer(mod.defaultScope(), factory);
        }

        public static <P extends NbtPipeline<Entity>> Type<Entity, P> forEntity(NbtSupermodBox mod, Function<NbtProcessor<Entity>, P> factory) {
            return forEntity(mod.defaultScope(), factory);
        }

        public static <P extends NbtPipeline<BlockEntity>> Type<BlockEntity, P> forBlockEntity(NbtSupermodBox mod, Function<NbtProcessor<BlockEntity>, P> factory) {
            return forBlockEntity(mod.defaultScope(), factory);
        }
    }
}