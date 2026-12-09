/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.core.client.gui.control.base;

import ru.mousecray.mousecore.api.anno.MethodReturnsNonnullByDefault;
import ru.mousecray.mousecore.core.client.gui.MGuiButton;
import ru.mousecray.mousecore.core.client.gui.component.lang.MGuiString;
import ru.mousecray.mousecore.core.client.gui.dim.GuiShape;
import ru.mousecray.mousecore.core.client.gui.event.GuiMouseClickEvent;

import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import java.util.function.Consumer;

@ParametersAreNonnullByDefault
@MethodReturnsNonnullByDefault
public abstract class MGuiBaseButton<T extends MGuiBaseButton<T>> extends MGuiButton<T> {
    @Nullable private Consumer<GuiMouseClickEvent<T>> onClickListener;

    public MGuiBaseButton(GuiShape shape, MGuiString text) {
        super(shape);
        setGuiString(text);
    }

    public void setOnClickListener(@Nullable Consumer<GuiMouseClickEvent<T>> listener) { onClickListener = listener; }
    @Nullable public Consumer<GuiMouseClickEvent<T>> getOnClickListener()              { return onClickListener; }

    @Override
    public void onClick(GuiMouseClickEvent<T> event) {
        if (onClickListener != null) onClickListener.accept(event);
    }
}