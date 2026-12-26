/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.core.mixin;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import ru.mousecray.mousecore.core.arch.event.MouseEvents;

@SuppressWarnings("resource")
@Mixin(FishingHook.class)
public abstract class MixinFishingHook {
    @Redirect(
            method = "retrieve",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/storage/loot/LootTable;getRandomItems(Lnet/minecraft/world/level/storage/loot/LootParams;)Lit/unimi/dsi/fastutil/objects/ObjectArrayList;"
            )
    )
    private ObjectArrayList<ItemStack> mousecore$modifyFishingDrops(LootTable lootTable, LootParams params) {
        ObjectArrayList<ItemStack> drops  = lootTable.getRandomItems(params);
        Player                     player = ((FishingHook) (Object) this).getPlayerOwner();
        if (player != null && !player.level().isClientSide() && MouseEvents.hasItemFishedListeners()) {
            MouseEvents.fireItemFished(player, drops);
        }
        return drops;
    }
}