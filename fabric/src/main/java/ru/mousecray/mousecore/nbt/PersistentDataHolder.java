/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.nbt;

import net.minecraft.nbt.CompoundTag;
import org.jetbrains.annotations.Nullable;

public interface PersistentDataHolder {
    String PERSISTENT_DATA_KEY = "MouseCoreData";

    @Nullable CompoundTag mousecore$getPersistentDataOrNull();
    CompoundTag mousecore$getOrCreatePersistentData();
    void mousecore$clearPersistentDataIfEmpty();
}