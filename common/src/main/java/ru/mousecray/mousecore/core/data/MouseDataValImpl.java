/*******************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 ******************************************************************************/

package ru.mousecray.mousecore.core.data;

import ru.mousecray.mousecore.api.anno.MethodReturnsNonnullByDefault;
import ru.mousecray.mousecore.api.customtype.CustomType;
import ru.mousecray.mousecore.api.data.MouseDataVal;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.Objects;

@ParametersAreNonnullByDefault
@MethodReturnsNonnullByDefault
public final class MouseDataValImpl implements MouseDataVal {
    private final String        name;
    private       CustomType<?> value;

    public MouseDataValImpl(String name, CustomType<?> value) {
        this.name = Objects.requireNonNull(name, "Name cannot be null");
        this.value = Objects.requireNonNull(value, "Value cannot be null");
    }

    @Override public String getName()                 { return name; }
    @Override public CustomType<?> getValue()         { return value; }
    @Override public void setValue(CustomType<?> val) { value = Objects.requireNonNull(val, "Value cannot be null"); }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof MouseDataVal that)) return false;
        return name.equals(that.getName()) && value.equals(that.getValue());
    }

    @Override public int hashCode()    { return Objects.hash(name, value); }
    @Override public String toString() { return name + "=" + value; }
}