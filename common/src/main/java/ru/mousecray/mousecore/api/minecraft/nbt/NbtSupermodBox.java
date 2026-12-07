/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.minecraft.nbt;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * Isolated NBT namespace bound to a specific mod ID.
 * <p>
 * All {@code on(...)} calls operate inside {@code <root> -> "mousecore" -> <modId>} by default.
 * Named sub-containers inside the mod's namespace can be obtained via {@link #container(String, String...)}.
 * Intentional root access is available only through {@link #unsafeRoot()}.
 */
public final class NbtSupermodBox {
    private final String modId;
    private final NbtBox defaultScope;

    NbtSupermodBox(String modId) {
        defaultScope = NbtBox.forMod(modId);
        this.modId = modId;
    }

    public String modId() {
        return modId;
    }

    /**
     * Returns this mod's default container scope ({@code <root> -> "mousecore" -> <modId>}).
     */
    public NbtBox defaultScope() {
        return defaultScope;
    }

    /**
     * Returns a named sub-container scope inside this mod's namespace:
     * {@code <root> -> "mousecore" -> <modId> -> <name> -> [subContainers...]}.
     */
    public NbtBox container(String name, String... subContainers) {
        return NbtBox.forMod(modId, name, subContainers);
    }

    /**
     * Returns a builder for a named sub-container inside this mod's namespace.
     */
    public NbtBox.Builder containerBuilder(String name, String... subContainers) {
        return NbtBox.builder(modId, name, subContainers);
    }

    /**
     * Explicitly returns the raw root-level scope bypassing {@code "mousecore" -> <modId>}.
     */
    public NbtBox unsafeRoot() {
        return NbtBox.unsafeRoot();
    }

    // --- Default mod container bindings (<root> -> "mousecore" -> <modId>) ---

    public NbtProcessor<ItemStack> on(ItemStack stack)        { return defaultScope.on(stack); }
    public NbtProcessor<Player> on(Player player)             { return defaultScope.on(player); }
    public NbtProcessor<Entity> on(Entity entity)             { return defaultScope.on(entity); }
    public NbtProcessor<BlockEntity> on(BlockEntity be)       { return defaultScope.on(be); }
    public NbtProcessor<CompoundTag> on(CompoundTag tag)      { return defaultScope.on(tag); }
    public <T> NbtProcessor<T> on(T obj, NbtTarget<T> target) { return defaultScope.on(obj, target); }
    public <T> NbtProcessor<T> onAny(T obj)                   { return defaultScope.onAny(obj); }
}