/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.event.client.screen;

import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import ru.mousecray.mousecore.api.arch.event.client.input.MouseButtonInputEvent;

import java.util.List;
import java.util.function.Consumer;

public class MouseScreenInitEvent extends MouseScreenEvent {
    private final MouseButtonInputEvent.Phase      phase;
    private final Consumer<GuiEventListener>       addWidget;
    private final Consumer<GuiEventListener>       removeWidget;
    private final List<? extends GuiEventListener> listeners;

    public MouseScreenInitEvent(
            Screen screen, MouseButtonInputEvent.Phase phase, Consumer<GuiEventListener> addWidget,
            Consumer<GuiEventListener> removeWidget, List<? extends GuiEventListener> listeners
    ) {
        super(screen);
        this.phase = phase;
        this.addWidget = addWidget;
        this.removeWidget = removeWidget;
        this.listeners = listeners;
    }

    @Override public boolean isCancelable()                    { return phase == MouseButtonInputEvent.Phase.PRE; }

    public MouseButtonInputEvent.Phase getPhase()              { return phase; }

    public void addListener(GuiEventListener listener)         { addWidget.accept(listener); }
    public void removeListener(GuiEventListener listener)      { removeWidget.accept(listener); }
    public List<? extends GuiEventListener> getListenersList() { return listeners; }
}