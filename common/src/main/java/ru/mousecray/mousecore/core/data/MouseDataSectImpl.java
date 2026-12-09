/*******************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 ******************************************************************************/

package ru.mousecray.mousecore.core.data;

import ru.mousecray.mousecore.api.anno.MethodReturnsNonnullByDefault;
import ru.mousecray.mousecore.api.customtype.CustomType;
import ru.mousecray.mousecore.api.data.MouseDataSect;
import ru.mousecray.mousecore.api.data.MouseDataVal;
import ru.mousecray.mousecore.api.utils.MouseStrings;

import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import java.util.*;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.function.Supplier;

@ParametersAreNonnullByDefault
@MethodReturnsNonnullByDefault
public class MouseDataSectImpl implements MouseDataSect {
    private final           String                 name;
    private final           boolean                threadSafe;
    @Nullable private final ReentrantReadWriteLock lock;

    private final Map<String, MouseDataSect> sects  = new LinkedHashMap<>();
    private final Map<String, MouseDataVal>  values = new LinkedHashMap<>();

    public MouseDataSectImpl(String name, boolean threadSafe) {
        this.name = Objects.requireNonNull(name, "Section name cannot be null");
        this.threadSafe = threadSafe;
        lock = threadSafe ? new ReentrantReadWriteLock() : null;
    }

    @Override public String getName()       { return name; }
    @Override public boolean isThreadSafe() { return threadSafe; }

    private <T> T readLock(Supplier<T> action) {
        if (lock == null) return action.get();
        lock.readLock().lock();
        try { return action.get(); } finally { lock.readLock().unlock(); }
    }

    private void writeLock(Runnable action) {
        if (lock == null) {
            action.run();
            return;
        }
        lock.writeLock().lock();
        try { action.run(); } finally { lock.writeLock().unlock(); }
    }

    @Override
    public MouseDataSect getOrCreateSect(String sectName) {
        Objects.requireNonNull(sectName, "Section name cannot be null");
        if (lock == null) return sects.computeIfAbsent(sectName, k -> new MouseDataSectImpl(k, false));
        lock.writeLock().lock();
        try {
            return sects.computeIfAbsent(sectName, k -> new MouseDataSectImpl(k, true));
        } finally { lock.writeLock().unlock(); }
    }

    @Nullable @Override
    public MouseDataSect getSect(String sectName) {
        return readLock(() -> sects.get(sectName));
    }

    @Override
    public boolean hasSect(String sectName) {
        return readLock(() -> sects.containsKey(sectName));
    }

    @Override
    public void putSect(MouseDataSect sect) {
        Objects.requireNonNull(sect, "Section cannot be null");
        writeLock(() -> sects.put(sect.getName(), sect));
    }

    @Override
    public boolean removeSect(String sectName) {
        if (lock == null) return sects.remove(sectName) != null;
        lock.writeLock().lock();
        try { return sects.remove(sectName) != null; } finally { lock.writeLock().unlock(); }
    }

    @Override
    public Collection<MouseDataSect> getSects() {
        return readLock(() -> List.copyOf(sects.values()));
    }

    @Override
    public int getSectCount() {
        return readLock(sects::size);
    }

    @Override
    public void put(String valName, CustomType<?> value) {
        Objects.requireNonNull(valName, "Value name cannot be null");
        Objects.requireNonNull(value, "Value cannot be null");
        writeLock(() -> values.put(valName, new MouseDataValImpl(valName, value)));
    }

    @Override
    public void putVal(MouseDataVal val) {
        Objects.requireNonNull(val, "MouseDataVal cannot be null");
        writeLock(() -> values.put(val.getName(), val));
    }

    @Nullable @Override
    public MouseDataVal get(String valName) {
        return readLock(() -> values.get(valName));
    }

    @Nullable @Override
    public CustomType<?> getVal(String valName) {
        return readLock(() -> {
            MouseDataVal v = values.get(valName);
            return v != null ? v.getValue() : null;
        });
    }

    @Override
    public boolean has(String valName) {
        return readLock(() -> values.containsKey(valName));
    }

    @Override
    public boolean remove(String valName) {
        if (lock == null) return values.remove(valName) != null;
        lock.writeLock().lock();
        try { return values.remove(valName) != null; } finally { lock.writeLock().unlock(); }
    }

    @Override
    public Collection<MouseDataVal> getValues() {
        return readLock(() -> List.copyOf(values.values()));
    }

    @Override
    public int getValueCount() {
        return readLock(values::size);
    }

    @Nullable @Override
    public MouseDataSect getSectByPath(String path) {
        path = MouseStrings.trimWith(path, true, '.');
        if (path == null || path.isEmpty()) return this;

        String[]      parts   = path.split("\\.");
        MouseDataSect current = this;
        for (String part : parts) {
            current = current.getSect(part);
            if (current == null) return null;
        }
        return current;
    }

    @Override
    public MouseDataSect getOrCreateSectByPath(String path) {
        path = MouseStrings.trimWith(path, true, '.');
        if (path == null || path.isEmpty()) return this;

        String[]      parts   = path.split("\\.");
        MouseDataSect current = this;
        for (String part : parts) {
            current = current.getOrCreateSect(part);
        }
        return current;
    }

    @Nullable @Override
    public CustomType<?> getValByPath(String path) {
        path = MouseStrings.trimWith(path, true, '.');
        if (path == null || path.isEmpty()) return null;

        int lastDot = path.lastIndexOf('.');
        if (lastDot == -1) return getVal(path);

        String sectPath = path.substring(0, lastDot);
        String valName  = path.substring(lastDot + 1);

        MouseDataSect sect = getSectByPath(sectPath);
        return sect != null ? sect.getVal(valName) : null;
    }

    @Nullable @Override
    public <T extends CustomType<?>> T getValByPath(String path, Class<T> typeClass) {
        CustomType<?> val = getValByPath(path);
        if (val == null) return null;
        if (typeClass.isInstance(val)) return typeClass.cast(val);
        return val.getCastPipeline().asValue(typeClass);
    }

    @Override
    public void putValByPath(String path, CustomType<?> value) {
        path = MouseStrings.trimWith(path, true, '.');
        if (path == null || path.isEmpty()) return;

        int lastDot = path.lastIndexOf('.');
        if (lastDot == -1) {
            put(path, value);
            return;
        }

        String sectPath = path.substring(0, lastDot);
        String valName  = path.substring(lastDot + 1);

        MouseDataSect sect = getOrCreateSectByPath(sectPath);
        sect.put(valName, value);
    }

    @Override
    public void clear() {
        writeLock(() -> {
            sects.clear();
            values.clear();
        });
    }

    @Override public boolean isEmpty() { return readLock(() -> sects.isEmpty() && values.isEmpty()); }

    @Override
    public String toString() {
        return readLock(() -> "MouseDataSect{name='" + name + "', sects=" + sects.size() + ", values=" + values.size() + '}');
    }
}