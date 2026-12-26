/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.event.client.screen;

import net.minecraft.client.gui.screens.Screen;
import ru.mousecray.mousecore.api.arch.event.client.input.MouseButtonInputEvent;

public class MouseScreenMouseClickedEvent extends MouseScreenEvent {
    private final MouseButtonInputEvent.Phase phase;
    private final double                      mouseX;
    private final double                      mouseY;
    private final int                         button;

    public MouseScreenMouseClickedEvent(Screen screen, MouseButtonInputEvent.Phase phase, double mouseX, double mouseY, int button) {
        super(screen);
        this.phase = phase;
        this.mouseX = mouseX;
        this.mouseY = mouseY;
        this.button = button;
    }

    @Override public boolean isCancelable()       { return phase == MouseButtonInputEvent.Phase.PRE; }

    public MouseButtonInputEvent.Phase getPhase() { return phase; }
    public double getMouseX()                     { return mouseX; }
    public double getMouseY()                     { return mouseY; }
    public int getButton()                        { return button; }
}