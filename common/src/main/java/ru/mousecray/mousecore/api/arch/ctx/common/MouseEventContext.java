/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.ctx.common;

import ru.mousecray.mousecore.api.arch.event.*;
import ru.mousecray.mousecore.api.utils.MouseSide;

import javax.annotation.Nullable;
import java.util.function.Consumer;
import java.util.function.Supplier;

public interface MouseEventContext {
    void registerCommonEvents(MouseCommonEvents listener, @Nullable Consumer<MouseEventOrder> orderConfigurer);

    default void registerCommonEvents(MouseCommonEvents listener) {
        registerCommonEvents(listener, null);
    }

    void registerServerEvents(MouseServerEvents listener, @Nullable Consumer<MouseEventOrder> orderConfigurer);

    default void registerServerEvents(MouseServerEvents listener) {
        registerServerEvents(listener, null);
    }

    void registerClientEvents(Supplier<MouseClientEvents> listenerSupplier, @Nullable Consumer<MouseEventOrder> orderConfigurer);

    default void registerClientEvents(Supplier<MouseClientEvents> listenerSupplier) {
        registerClientEvents(listenerSupplier, null);
    }

    <L extends MouseEventListener> void registerCustomEvents(
            MouseSide side,
            Class<L> listenerInterface,
            Supplier<L> listenerSupplier,
            @Nullable Consumer<MouseEventOrder> orderConfigurer
    );

    default <L extends MouseEventListener> void registerCustomEvents(
            MouseSide side,
            Class<L> listenerInterface,
            Supplier<L> listenerSupplier
    ) {
        registerCustomEvents(side, listenerInterface, listenerSupplier, null);
    }

    default <L extends MouseEventListener> void registerCustomEvents(
            Class<L> listenerInterface,
            L listener,
            @Nullable Consumer<MouseEventOrder> orderConfigurer
    ) {
        registerCustomEvents(MouseSide.BOTH, listenerInterface, () -> listener, orderConfigurer);
    }

    default <L extends MouseEventListener> void registerCustomEvents(Class<L> listenerInterface, L listener) {
        registerCustomEvents(MouseSide.BOTH, listenerInterface, () -> listener, null);
    }
}