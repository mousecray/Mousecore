/*******************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 ******************************************************************************/

package ru.mousecray.mousecore.api.data;

import ru.mousecray.mousecore.api.anno.MethodReturnsNonnullByDefault;
import ru.mousecray.mousecore.api.customtype.CustomType;
import ru.mousecray.mousecore.api.customtype.type.IValType;
import ru.mousecray.mousecore.api.platform.DataTypeFactory;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodReturnsNonnullByDefault
public interface MouseDataVal {
    String getName();
    CustomType<?> getValue();
    void setValue(CustomType<?> value);

    static MouseDataVal create(String name, CustomType<?> value) { return DataTypeFactory.getInstance().createVal(name, value); }

    default IValType getType()                                   { return getValue().getValType(); }

    @SuppressWarnings("unchecked")
    default <T extends CustomType<?>> T getCast(Class<T> typeClass) {
        CustomType<?> val = getValue();
        if (typeClass.isInstance(val)) return (T) val;
        return val.getCastPipeline().asValue(typeClass);
    }
}