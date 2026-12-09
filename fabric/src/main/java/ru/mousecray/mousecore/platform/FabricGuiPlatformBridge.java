package ru.mousecray.mousecore.platform;

import net.minecraft.client.gui.components.AbstractWidget;
import ru.mousecray.mousecore.api.platform.GuiPlatformBridge;

public class FabricGuiPlatformBridge extends GuiPlatformBridge {
    @Override public int getPackedFGColor(AbstractWidget widget)             { return 0; }
    @Override public void setPackedFGColor(AbstractWidget widget, int color) { }
    @Override public void clearPackedFGColor(AbstractWidget widget)          { }
}