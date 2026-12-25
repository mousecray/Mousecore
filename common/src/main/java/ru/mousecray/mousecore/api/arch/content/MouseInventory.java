/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.content;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Nameable;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import ru.mousecray.mousecore.api.minecraft.achor.MouseAnchorParser;

import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;

@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public abstract class MouseInventory implements Container, Nameable, MouseAnchorParser {
    private                 NonNullList<ItemStack> inventory;
    private final           String                 modId;
    private final           String                 specificName;
    @Nullable private final String                 customName;

    public MouseInventory(String modId, int invSize, String specificName, @Nullable String customName) {
        this.modId = modId;
        this.specificName = specificName;
        this.customName = customName;
        inventory = NonNullList.withSize(invSize, ItemStack.EMPTY);
    }

    @Override
    public Component getName() {
        return hasCustomName()
                ? Component.literal(customName)
                : Component.translatable("container." + modId + "." + specificName);
    }

    @Override
    public boolean hasCustomName() {
        return customName != null && !customName.isEmpty();
    }

    @Override
    public Component getDisplayName() {
        return getName();
    }

    @Override
    public int getContainerSize() {
        return inventory.size();
    }

    @Override
    public ItemStack getItem(int index) {
        return index >= 0 && index < inventory.size() ? inventory.get(index) : ItemStack.EMPTY;
    }

    public NonNullList<ItemStack> getStacks() {
        return inventory;
    }

    @Override
    public ItemStack removeItem(int index, int count) {
        ItemStack stack = ContainerHelper.removeItem(inventory, index, count);
        if (!stack.isEmpty()) setChanged();
        return stack;
    }

    @Override
    public ItemStack removeItemNoUpdate(int index) {
        return ContainerHelper.takeItem(inventory, index);
    }

    @Override
    public void setItem(int index, @Nullable ItemStack stack) {
        if (stack == null) stack = ItemStack.EMPTY;
        inventory.set(index, stack);
        if (!stack.isEmpty() && stack.getCount() > getMaxStackSize()) {
            stack.setCount(getMaxStackSize());
        }
        setChanged();
    }

    public ItemStack addItem(ItemStack stack) {
        ItemStack itemstack = stack.copy();

        for (int i = 0; i < getContainerSize(); ++i) {
            ItemStack itemstack1 = getItem(i);

            if (itemstack1.isEmpty()) {
                setItem(i, itemstack);
                setChanged();
                return ItemStack.EMPTY;
            }

            if (ItemStack.isSameItemSameTags(itemstack1, itemstack)) {
                int j = Math.min(getMaxStackSize(), itemstack1.getMaxStackSize());
                int k = Math.min(itemstack.getCount(), j - itemstack1.getCount());

                if (k > 0) {
                    itemstack1.grow(k);
                    itemstack.shrink(k);

                    if (itemstack.isEmpty()) {
                        setChanged();
                        return ItemStack.EMPTY;
                    }
                }
            }
        }

        if (itemstack.getCount() != stack.getCount()) setChanged();
        return itemstack;
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack itemstack : inventory) {
            if (!itemstack.isEmpty()) return false;
        }
        return true;
    }

    @Override
    public int getMaxStackSize() {
        return 64;
    }

    @Override
    public void setChanged() { }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }

    @Override
    public boolean canPlaceItem(int index, ItemStack stack) {
        return true;
    }

    @Override
    public void clearContent() {
        inventory.clear();
        setChanged();
    }

    @Override
    public void writeToNbt(@Nullable CompoundTag compound) {
        if (compound != null) ContainerHelper.saveAllItems(compound, inventory);
    }

    @Override
    public void readFromNbt(@Nullable CompoundTag compound) {
        inventory = NonNullList.withSize(getContainerSize(), ItemStack.EMPTY);
        if (compound != null) ContainerHelper.loadAllItems(compound, inventory);
    }

    public void copy(@Nullable MouseInventory inv) {
        if (inv != null) {
            for (int i = 0; i < inv.getContainerSize() && i < getContainerSize(); ++i) {
                ItemStack stack = inv.getItem(i);
                inventory.set(i, stack.isEmpty() ? ItemStack.EMPTY : stack.copy());
            }
        }
    }
}