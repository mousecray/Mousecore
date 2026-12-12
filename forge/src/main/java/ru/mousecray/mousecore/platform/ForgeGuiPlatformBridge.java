package ru.mousecray.mousecore.platform;

import net.minecraft.client.gui.components.AbstractWidget;
import ru.mousecray.mousecore.api.platform.GuiPlatformBridge;
import ru.mousecray.mousecore.mixin.AbstractWidgetAccessor;

public class ForgeGuiPlatformBridge extends GuiPlatformBridge {

    @Override
    public int getPackedFGColor(AbstractWidget widget) {
        int color = ((AbstractWidgetAccessor) widget).mousecore$getPackedFGColor();
        return color == AbstractWidget.UNSET_FG_COLOR ? 0 : color;
    }

    @Override
    public void setPackedFGColor(AbstractWidget widget, int color) {
        widget.setFGColor(color);
    }

    @Override
    public void clearPackedFGColor(AbstractWidget widget) {
        widget.clearFGColor();
    }
}