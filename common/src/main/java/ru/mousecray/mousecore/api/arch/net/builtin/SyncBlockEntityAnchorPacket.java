/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.net.builtin;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import ru.mousecray.mousecore.api.arch.net.MousePacket;

public record SyncBlockEntityAnchorPacket(BlockPos pos, ResourceLocation anchorId, boolean removed, CompoundTag data) implements MousePacket { }