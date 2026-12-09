/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.core.client.gui.control.base;

import ru.mousecray.mousecore.api.anno.MethodReturnsNonnullByDefault;
import ru.mousecray.mousecore.core.client.gui.MGuiTextField;
import ru.mousecray.mousecore.core.client.gui.component.lang.MGuiString;
import ru.mousecray.mousecore.core.client.gui.dim.GuiShape;
import ru.mousecray.mousecore.core.client.gui.event.GuiTextTypedEvent;

import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import java.util.function.Consumer;

@ParametersAreNonnullByDefault
@MethodReturnsNonnullByDefault
public abstract class MGuiBaseTextField<T extends MGuiBaseTextField<T>> extends MGuiTextField<T> {
    @Nullable private Consumer<GuiTextTypedEvent<T>> onTextTypedListener;

    public MGuiBaseTextField(GuiShape shape, MGuiString placeholder) {
        super(shape);
        setPlaceholder(placeholder);
    }

    public void setOnTextTypedListener(@Nullable Consumer<GuiTextTypedEvent<T>> listener) { onTextTypedListener = listener; }
    @Nullable public Consumer<GuiTextTypedEvent<T>> getOnTextTypedListener()              { return onTextTypedListener; }

    @Override
    protected void onTextTyped(GuiTextTypedEvent<T> event) {
        super.onTextTyped(event);
        if (onTextTypedListener != null && !event.isCancelled()) onTextTypedListener.accept(event);
    }
}