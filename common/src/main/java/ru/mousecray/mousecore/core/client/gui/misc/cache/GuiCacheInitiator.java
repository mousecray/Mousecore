/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.core.client.gui.misc.cache;

import ru.mousecray.mousecore.api.anno.MethodReturnsNonnullByDefault;
import ru.mousecray.mousecore.core.client.gui.MGuiElement;
import ru.mousecray.mousecore.core.client.gui.MGuiPanel;
import ru.mousecray.mousecore.core.client.gui.MGuiScreen;

import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import java.lang.ref.WeakReference;
import java.util.function.Supplier;

@ParametersAreNonnullByDefault
@MethodReturnsNonnullByDefault
public class GuiCacheInitiator<D extends MGuiPanel<?>> {
    private final     String                    key;
    @Nullable private WeakReference<MGuiScreen> screen;
    @Nullable private WeakReference<D>          parent;

    GuiCacheInitiator(String key) { this.key = key; }

    public GuiCacheInitiator<D> setScreen(MGuiScreen screen) {
        this.screen = new WeakReference<>(screen);
        return this;
    }

    public GuiCacheInitiator<D> setParent(@Nullable D parent) {
        this.parent = parent != null ? new WeakReference<>(parent) : null;
        return this;
    }

    public <T extends MGuiElement<?>> GuiSimpleCacheBuilder<T, D> construct(Supplier<T> obj) {
        GuiSimpleCacheBuilder<T, D> delegate = new GuiSimpleCacheBuilder<>();
        delegate.setKey(key);
        if (screen != null) delegate.setScreen(screen);
        delegate.setParent(parent);
        delegate.setObj(obj);
        return delegate;
    }

    public <T extends MGuiElement<?>, M extends GuiCacheBuilder<T, D, M>, X extends GuiCacheBuilder<T, D, M>> X construct(X delegate, Supplier<T> obj) {
        delegate.setKey(key);
        if (screen != null) delegate.setScreen(screen);
        delegate.setParent(parent);
        delegate.setObj(obj);
        return delegate;
    }
}