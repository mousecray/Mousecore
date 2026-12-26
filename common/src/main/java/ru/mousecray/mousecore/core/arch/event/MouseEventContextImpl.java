/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.core.arch.event;

import ru.mousecray.mousecore.api.arch.ctx.common.MouseEventContext;
import ru.mousecray.mousecore.api.arch.event.*;
import ru.mousecray.mousecore.api.platform.PlatformHelper;
import ru.mousecray.mousecore.api.utils.MouseSide;

import javax.annotation.Nullable;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Supplier;

public final class MouseEventContextImpl implements MouseEventContext {
    private final String modId;

    public MouseEventContextImpl(String modId) {
        this.modId = modId;
    }

    @Override
    public void registerCommonEvents(MouseCommonEvents listener, @Nullable Consumer<MouseEventOrder> orderConfigurer) {
        Objects.requireNonNull(listener, "Common event listener cannot be null");
        MouseEventBus.register(modId, MouseSide.BOTH, MouseCommonEvents.class, listener, orderConfigurer);
    }

    @Override
    public void registerServerEvents(MouseServerEvents listener, @Nullable Consumer<MouseEventOrder> orderConfigurer) {
        Objects.requireNonNull(listener, "Server event listener cannot be null");
        MouseEventBus.register(modId, MouseSide.SERVER, MouseServerEvents.class, listener, orderConfigurer);
    }

    @Override
    public void registerClientEvents(Supplier<MouseClientEvents> listenerSupplier, @Nullable Consumer<MouseEventOrder> orderConfigurer) {
        Objects.requireNonNull(listenerSupplier, "Client event listener supplier cannot be null");
        if (!PlatformHelper.getInstance().isClientSide()) return;
        MouseClientEvents listener = listenerSupplier.get();
        if (listener == null) return;
        MouseEventBus.register(modId, MouseSide.CLIENT, MouseClientEvents.class, listener, orderConfigurer);
    }

    @Override
    public <L extends MouseEventListener> void registerCustomEvents(
            MouseSide side,
            Class<L> listenerInterface,
            Supplier<L> listenerSupplier,
            @Nullable Consumer<MouseEventOrder> orderConfigurer
    ) {
        Objects.requireNonNull(side, "MouseSide cannot be null");
        Objects.requireNonNull(listenerInterface, "Listener interface cannot be null");
        Objects.requireNonNull(listenerSupplier, "Listener supplier cannot be null");

        if (side == MouseSide.CLIENT && !PlatformHelper.getInstance().isClientSide()) return;

        if (!listenerInterface.isInterface()) {
            throw new IllegalArgumentException("Custom event listener type must be an interface: " + listenerInterface.getName());
        }
        if (listenerInterface == MouseEventListener.class || !MouseEventListener.class.isAssignableFrom(listenerInterface)) {
            throw new IllegalArgumentException("Custom event listener interface must extend MouseEventListener: " + listenerInterface.getName());
        }
        if (side != MouseSide.CLIENT && MouseClientEvents.class.isAssignableFrom(listenerInterface)) {
            throw new IllegalArgumentException("MouseClientEvents must be registered with MouseSide.CLIENT");
        }

        L listener = listenerSupplier.get();
        if (listener == null) return;
        MouseEventBus.register(modId, side, listenerInterface, listener, orderConfigurer);
    }
}