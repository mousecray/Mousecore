/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.core.mixin;

import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import ru.mousecray.mousecore.api.minecraft.achor.MouseAnchorHolder;
import ru.mousecray.mousecore.api.minecraft.achor.MouseAnchorType;

import javax.annotation.Nullable;
import java.util.IdentityHashMap;
import java.util.Map;

@Mixin(LevelChunk.class)
public abstract class MixinLevelChunkAnchor implements MouseAnchorHolder {
    @Unique
    @Nullable
    private Map<MouseAnchorType<?>, Object> mousecore$anchors;

    @Override
    @Nullable
    public Map<MouseAnchorType<?>, Object> mousecore$getAnchorsOrNull() {
        return mousecore$anchors;
    }

    @Override
    public Map<MouseAnchorType<?>, Object> mousecore$getOrCreateAnchors() {
        if (mousecore$anchors == null) mousecore$anchors = new IdentityHashMap<>();
        return mousecore$anchors;
    }
}