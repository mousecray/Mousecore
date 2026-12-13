/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.minecraft.achor;

import net.minecraft.nbt.CompoundTag;

public interface MouseAnchorParser {
    void readFromNbt(CompoundTag tag);
    void writeToNbt(CompoundTag tag);
}