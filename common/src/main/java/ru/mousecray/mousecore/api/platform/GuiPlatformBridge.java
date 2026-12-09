package ru.mousecray.mousecore.api.platform;

import net.minecraft.client.gui.components.AbstractWidget;
import org.jetbrains.annotations.Nullable;

import java.util.ServiceLoader;

public abstract class GuiPlatformBridge {
    @Nullable
    private static final GuiPlatformBridge INSTANCE = ServiceLoader
            .load(GuiPlatformBridge.class, GuiPlatformBridge.class.getClassLoader())
            .findFirst()
            .orElse(null);

    protected GuiPlatformBridge() { }

    public static GuiPlatformBridge getInstance() {
        if (INSTANCE == null) {
            throw new IllegalStateException(
                    """
                            ===============================================================
                            [Mousecore API] Critical error: GuiPlatformBridge implementation is missing!
                            Neither 'mousecore-fabric' nor 'mousecore-forge' platform service was loaded.
                            Please verify your mod installation, META-INF/services registration, or contact the author.
                            ==============================================================="""
            );
        }
        return INSTANCE;
    }

    public abstract int getPackedFGColor(AbstractWidget widget);

    public abstract void setPackedFGColor(AbstractWidget widget, int color);

    public abstract void clearPackedFGColor(AbstractWidget widget);
}