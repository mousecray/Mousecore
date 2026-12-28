package ru.mousecray.mousecore.core.client.gui;

import net.minecraft.resources.ResourceLocation;
import ru.mousecray.mousecore.api.utils.MouseStaticData;
import ru.mousecray.mousecore.core.client.gui.dim.GuiVector;

public final class MGuiStaticData {
    public static final ResourceLocation CONTROLS_TEXTURES      = ResourceLocation.tryBuild(MouseStaticData.MOUSECORE_MOD_ID, "textures/gui/controls.png");
    public static final GuiVector        CONTROLS_TEXTURES_SIZE = GuiVector.of(256);

    private MGuiStaticData() { throw new UnsupportedOperationException("Cannot create utility class"); }
}