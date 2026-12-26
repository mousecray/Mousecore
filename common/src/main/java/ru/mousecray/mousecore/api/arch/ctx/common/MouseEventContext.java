/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.ctx.common;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Collection;
import java.util.List;
import java.util.function.Consumer;

public interface MouseEventContext {
    void onLivingAllowDeath(LivingAllowDeathListener listener);
    void onLivingDeath(LivingDeathListener listener);
    void onLivingDrops(LivingDropsListener listener);
    void onPlayerDrops(PlayerDropsListener listener);
    void onItemToss(ItemTossListener listener);
    void onItemPickup(ItemPickupListener listener);
    void onPlayerAttack(PlayerAttackListener listener);
    void onLivingHurt(LivingHurtListener listener);
    void onItemCrafted(ItemCraftedListener listener);
    void onItemFished(ItemFishedListener listener);
    void onBlockHarvestDrops(BlockHarvestDropsListener listener);
    void onPlayerTick(Consumer<Player> listener);

    @FunctionalInterface
    interface LivingAllowDeathListener {
        boolean shouldCancelDeath(LivingEntity entity, DamageSource source);
    }

    @FunctionalInterface
    interface LivingDeathListener {
        void onDeath(LivingEntity entity, DamageSource source);
    }

    @FunctionalInterface
    interface LivingDropsListener {
        void onDrops(LivingEntity entity, DamageSource source, Collection<ItemEntity> drops);
    }

    @FunctionalInterface
    interface PlayerDropsListener {
        void onDrops(Player player, DamageSource source, Collection<ItemEntity> drops);
    }

    @FunctionalInterface
    interface ItemTossListener {
        void onToss(Player player, ItemEntity itemEntity);
    }

    @FunctionalInterface
    interface ItemPickupListener {
        boolean shouldCancelPickup(Player player, ItemEntity itemEntity);
    }

    @FunctionalInterface
    interface PlayerAttackListener {
        boolean shouldCancelAttack(Player player, Entity target);
    }

    @FunctionalInterface
    interface LivingHurtListener {
        boolean shouldCancelHurt(LivingEntity entity, DamageSource source, float amount);
    }

    @FunctionalInterface
    interface ItemCraftedListener {
        void onCrafted(Player player, ItemStack crafted);
    }

    @FunctionalInterface
    interface ItemFishedListener {
        void onFished(Player player, List<ItemStack> drops);
    }

    @FunctionalInterface
    interface BlockHarvestDropsListener {
        void onHarvestDrops(Player player, ServerLevel level, BlockPos pos, BlockState state, List<ItemStack> drops);
    }
}