/*******************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 ******************************************************************************/

package ru.mousecray.mousecore.api.utils;

import net.minecraft.resources.ResourceLocation;
import ru.mousecray.mousecore.core.client.gui.dim.GuiVector;

public class MouseStaticData {
    public static final ResourceLocation CONTROLS_TEXTURES;
    public static final GuiVector        CONTROLS_TEXTURES_SIZE = GuiVector.of(256);

    public static final String MOUSECORE_MOD_ID      = "mousecore";
    public static final String MOUSECORE_MOD_NAME    = "Mousecore";
    public static final String MOUSECORE_API_ID      = "mousecore_api";
    public static final String MOUSECORE_API_VERSION = "1.0";

    static {
        CONTROLS_TEXTURES = ResourceLocation.tryBuild(MOUSECORE_MOD_ID, "textures/gui/controls.png");
        if (CONTROLS_TEXTURES == null) throw new NullPointerException("Controls texture resource location is null");
    }

    private MouseStaticData() { throw new UnsupportedOperationException("Cannot create utility class"); }
}