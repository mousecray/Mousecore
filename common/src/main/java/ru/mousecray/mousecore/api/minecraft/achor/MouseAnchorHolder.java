/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.minecraft.achor;


import javax.annotation.Nullable;
import java.util.Map;

public interface MouseAnchorHolder {
    @Nullable Map<MouseAnchorType<?>, Object> mousecore$getAnchorsOrNull();
    Map<MouseAnchorType<?>, Object> mousecore$getOrCreateAnchors();
    void mousecore$clearAnchorsCache();
}