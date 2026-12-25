/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.content.build;

import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;

public class MCContext {
    private final Map<String, Object> data   = new HashMap<>();
    private       boolean             isBuilt;
    private       int                 nextID = 0;

    public MCContext()                                                        { }

    public static MCContext create()                                          { return new MCContext(); }
    public static MCContext create(Object... contextObj)                      { return new MCContext(contextObj); }
    public static MCContext create(String[] contextKeys, Object[] contextObj) { return new MCContext(contextKeys, contextObj); }

    public MCContext(Object... contextObj) {
        for (Object o : contextObj) data.put(String.valueOf(nextID++), o);
    }

    public MCContext(String[] contextKeys, Object[] contextObj) {
        if (contextKeys.length != contextObj.length) throw new IllegalArgumentException("Array length mismatch");
        for (int i = 0; i < contextKeys.length; ++i) data.put(contextKeys[i], contextObj[i]);
    }

    public <T> MCContext put(T obj) {
        if (isBuilt) throw new IllegalStateException("Context is already built");
        data.put(String.valueOf(nextID++), obj);
        return this;
    }

    public <T> MCContext put(String key, T obj) {
        if (isBuilt) throw new IllegalStateException("Context is already built");
        data.put(key, obj);
        return this;
    }

    @SuppressWarnings("unchecked")
    public <T> T get() {
        if (!isBuilt) throw new IllegalStateException("Context is not built");
        if (nextID <= 0) throw new NoSuchElementException("Context has no more unnamed elements");
        return (T) data.get(String.valueOf(--nextID));
    }

    @SuppressWarnings("unchecked")
    public <T> T get(String key) {
        if (!isBuilt) throw new IllegalStateException("Context is not built");
        return (T) data.get(key);
    }

    @SuppressWarnings("unchecked")
    public <T> T get(Class<T> ignored) {
        if (!isBuilt) throw new IllegalStateException("Context is not built");
        if (nextID <= 0) throw new NoSuchElementException("Context has no more unnamed elements");
        return (T) data.get(String.valueOf(--nextID));
    }

    @SuppressWarnings("unchecked")
    public <T> T get(String key, Class<T> ignored) {
        if (!isBuilt) throw new IllegalStateException("Context is not built");
        return (T) data.get(key);
    }

    public MCContext build() {
        isBuilt = true;
        return this;
    }
}