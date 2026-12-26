/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.core.arch.event;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import ru.mousecray.mousecore.api.arch.ctx.common.MouseEventContext;

import java.util.Collection;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

public final class MouseEvents implements MouseEventContext {
    private static final List<LivingAllowDeathListener>  LIVING_ALLOW_DEATH  = new CopyOnWriteArrayList<>();
    private static final List<LivingDeathListener>       LIVING_DEATH        = new CopyOnWriteArrayList<>();
    private static final List<LivingDropsListener>       LIVING_DROPS        = new CopyOnWriteArrayList<>();
    private static final List<PlayerDropsListener>       PLAYER_DROPS        = new CopyOnWriteArrayList<>();
    private static final List<ItemTossListener>          ITEM_TOSS           = new CopyOnWriteArrayList<>();
    private static final List<ItemPickupListener>        ITEM_PICKUP         = new CopyOnWriteArrayList<>();
    private static final List<PlayerAttackListener>      PLAYER_ATTACK       = new CopyOnWriteArrayList<>();
    private static final List<LivingHurtListener>        LIVING_HURT         = new CopyOnWriteArrayList<>();
    private static final List<ItemCraftedListener>       ITEM_CRAFTED        = new CopyOnWriteArrayList<>();
    private static final List<ItemFishedListener>        ITEM_FISHED         = new CopyOnWriteArrayList<>();
    private static final List<BlockHarvestDropsListener> BLOCK_HARVEST_DROPS = new CopyOnWriteArrayList<>();
    private static final List<Consumer<Player>>          PLAYER_TICK         = new CopyOnWriteArrayList<>();

    public MouseEvents(String modId)                                              { }

    @Override public void onLivingAllowDeath(LivingAllowDeathListener listener)   { LIVING_ALLOW_DEATH.add(listener); }
    @Override public void onLivingDeath(LivingDeathListener listener)             { LIVING_DEATH.add(listener); }
    @Override public void onLivingDrops(LivingDropsListener listener)             { LIVING_DROPS.add(listener); }
    @Override public void onPlayerDrops(PlayerDropsListener listener)             { PLAYER_DROPS.add(listener); }
    @Override public void onItemToss(ItemTossListener listener)                   { ITEM_TOSS.add(listener); }
    @Override public void onItemPickup(ItemPickupListener listener)               { ITEM_PICKUP.add(listener); }
    @Override public void onPlayerAttack(PlayerAttackListener listener)           { PLAYER_ATTACK.add(listener); }
    @Override public void onLivingHurt(LivingHurtListener listener)               { LIVING_HURT.add(listener); }
    @Override public void onItemCrafted(ItemCraftedListener listener)             { ITEM_CRAFTED.add(listener); }
    @Override public void onItemFished(ItemFishedListener listener)               { ITEM_FISHED.add(listener); }
    @Override public void onBlockHarvestDrops(BlockHarvestDropsListener listener) { BLOCK_HARVEST_DROPS.add(listener); }
    @Override public void onPlayerTick(Consumer<Player> listener)                 { PLAYER_TICK.add(listener); }

    public static boolean hasLivingDropsListeners()                               { return !LIVING_DROPS.isEmpty(); }
    public static boolean hasPlayerDropsListeners()                               { return !PLAYER_DROPS.isEmpty(); }
    public static boolean hasItemFishedListeners()                                { return !ITEM_FISHED.isEmpty(); }
    public static boolean hasBlockHarvestDropsListeners()                         { return !BLOCK_HARVEST_DROPS.isEmpty(); }

    public static boolean fireLivingAllowDeath(LivingEntity entity, DamageSource source) {
        for (LivingAllowDeathListener listener : LIVING_ALLOW_DEATH) if (listener.shouldCancelDeath(entity, source)) return true;
        return false;
    }

    public static void fireLivingDeath(LivingEntity entity, DamageSource source) {
        for (LivingDeathListener listener : LIVING_DEATH) listener.onDeath(entity, source);
    }

    public static void fireLivingDrops(LivingEntity entity, DamageSource source, Collection<ItemEntity> drops) {
        for (LivingDropsListener listener : LIVING_DROPS) listener.onDrops(entity, source, drops);
    }

    public static void firePlayerDrops(Player player, DamageSource source, Collection<ItemEntity> drops) {
        for (PlayerDropsListener listener : PLAYER_DROPS) listener.onDrops(player, source, drops);
    }

    public static void fireItemToss(Player player, ItemEntity itemEntity) {
        for (ItemTossListener listener : ITEM_TOSS) listener.onToss(player, itemEntity);
    }

    public static boolean fireItemPickup(Player player, ItemEntity itemEntity) {
        for (ItemPickupListener listener : ITEM_PICKUP) if (listener.shouldCancelPickup(player, itemEntity)) return true;
        return false;
    }

    public static boolean firePlayerAttack(Player player, Entity target) {
        for (PlayerAttackListener listener : PLAYER_ATTACK) if (listener.shouldCancelAttack(player, target)) return true;
        return false;
    }

    public static boolean fireLivingHurt(LivingEntity entity, DamageSource source, float amount) {
        for (LivingHurtListener listener : LIVING_HURT) if (listener.shouldCancelHurt(entity, source, amount)) return true;
        return false;
    }

    public static void fireItemCrafted(Player player, ItemStack crafted) {
        for (ItemCraftedListener listener : ITEM_CRAFTED) listener.onCrafted(player, crafted);
    }

    public static void fireItemFished(Player player, List<ItemStack> drops) {
        for (ItemFishedListener listener : ITEM_FISHED) listener.onFished(player, drops);
    }

    public static void fireBlockHarvestDrops(Player player, ServerLevel level, BlockPos pos, BlockState state, List<ItemStack> drops) {
        for (BlockHarvestDropsListener listener : BLOCK_HARVEST_DROPS) listener.onHarvestDrops(player, level, pos, state, drops);
    }

    public static void firePlayerTick(Player player) {
        for (Consumer<Player> listener : PLAYER_TICK) listener.accept(player);
    }
}