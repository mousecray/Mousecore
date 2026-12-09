/*******************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 ******************************************************************************/

package ru.mousecray.mousecore.api.data;

import ru.mousecray.mousecore.api.anno.MethodReturnsNonnullByDefault;
import ru.mousecray.mousecore.api.customtype.CustomType;
import ru.mousecray.mousecore.api.platform.DataTypeFactory;

import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import java.util.Collection;

@ParametersAreNonnullByDefault
@MethodReturnsNonnullByDefault
public interface MouseDataSect {
    String getName();
    boolean isThreadSafe();

    static MouseDataSect create(String name)           { return DataTypeFactory.getInstance().createSect(name, false); }
    static MouseDataSect createThreadSafe(String name) { return DataTypeFactory.getInstance().createSect(name, true); }

    MouseDataSect getOrCreateSect(String name);
    @Nullable MouseDataSect getSect(String name);
    boolean hasSect(String name);
    void putSect(MouseDataSect sect);
    boolean removeSect(String name);
    Collection<MouseDataSect> getSects();
    int getSectCount();

    void put(String name, CustomType<?> value);
    void putVal(MouseDataVal val);
    @Nullable MouseDataVal get(String name);
    @Nullable CustomType<?> getVal(String name);

    @SuppressWarnings("unchecked")
    @Nullable
    default <T extends CustomType<?>> T get(String name, Class<T> typeClass) {
        CustomType<?> val = getVal(name);
        if (val == null) return null;
        if (typeClass.isInstance(val)) return (T) val;
        return val.getCastPipeline().asValue(typeClass);
    }

    boolean has(String name);
    boolean remove(String name);
    Collection<MouseDataVal> getValues();
    int getValueCount();

    @Nullable MouseDataSect getSectByPath(String path);
    MouseDataSect getOrCreateSectByPath(String path);

    @Nullable CustomType<?> getValByPath(String path);
    @Nullable <T extends CustomType<?>> T getValByPath(String path, Class<T> typeClass);
    void putValByPath(String path, CustomType<?> value);

    void clear();
    boolean isEmpty();
}