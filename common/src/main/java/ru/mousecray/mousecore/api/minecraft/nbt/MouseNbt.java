/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.minecraft.nbt;

/**
 * Entry point for creating an isolated {@link NbtSupermodBox} namespace for a mod.
 */
public final class MouseNbt {
    private MouseNbt() { }

    /**
     * Creates a mod-scoped NBT facade whose default container is
     * {@code <root> -> "mousecore" -> <modId>}.
     *
     * @param modId your mod ID
     */
    public static NbtSupermodBox forMod(String modId) { return new NbtSupermodBox(modId); }

    /**
     * Explicitly returns the raw root-level scope bypassing the {@code "mousecore" -> <modId>} hierarchy.
     * Use only when you intentionally need to access the target's root {@link net.minecraft.nbt.CompoundTag}.
     */
    public static NbtBox unsafeRoot() { return NbtBox.unsafeRoot(); }
}