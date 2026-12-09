/*
 * ******************************************************************************
 *  * Copyright © 2026 mousecray
 *  * Licensed under the GNU Lesser General Public License, Version 3.0
 *  *****************************************************************************
 */

package ru.mousecray.mousecore.api.customtype.values.number;

import ru.mousecray.mousecore.api.anno.MethodReturnsNonnullByDefault;
import ru.mousecray.mousecore.api.customtype.NumberType;
import ru.mousecray.mousecore.api.customtype.type.IValType;
import ru.mousecray.mousecore.api.customtype.type.ValType;
import ru.mousecray.mousecore.api.data.io.MouseDataOutput;
import ru.mousecray.mousecore.api.error.ValueFormatException;
import ru.mousecray.mousecore.api.utils.MouseNumbers;
import ru.mousecray.mousecore.api.utils.MouseStrings;
import ru.mousecray.mousecore.core.data.io.MouseDataInputStream;
import ru.mousecray.mousecore.core.data.io.MouseDataOutputStream;

import javax.annotation.ParametersAreNonnullByDefault;
import java.io.IOException;

@ParametersAreNonnullByDefault
@MethodReturnsNonnullByDefault
public final class IntegralType extends NumberType<Long> {
    public static final IntegralType MIN  = new IntegralType(Long.MIN_VALUE);
    public static final IntegralType MAX  = new IntegralType(Long.MAX_VALUE);
    public static final IntegralType NULL = new IntegralType(0L);

    static {
        storage.put(IntegralType.class, str -> {
            str = MouseStrings.trimWith(str, true, '\t');
            if (str == null || str.isEmpty()) throw new ValueFormatException();
            Double v = MouseNumbers.tryParseDouble(str);
            if (v != null) return create(v.longValue());
            throw new ValueFormatException();
        });

        binaryStorage.put(IntegralType.class, in -> create(MouseDataInputStream.decodeZigZag64(in.readVarLong())));
    }

    private IntegralType(long value) { super(value); }

    public static IntegralType create(long value) {
        if (MIN.asNumber() >= value) return MIN;
        else if (MAX.asNumber() <= value) return MAX;
        else if (value == 0) return NULL;
        else return new IntegralType(value);
    }

    @Override public IValType getValType()                                                { return ValType.INTEGRAL; }

    public static IntegralType calcMedium(IntegralType min, IntegralType max)             { return create((long) (min.value * 0.5D + max.value * 0.5D)); }
    public static IntegralType calcLow(IntegralType min, IntegralType max)                { return create((long) (min.value * 0.75D + max.value * 0.25D)); }
    public static IntegralType calcHigh(IntegralType min, IntegralType max)               { return create((long) (min.value * 0.25D + max.value * 0.75D)); }

    @Override public Long asNumber()                                                      { return value; }

    @SuppressWarnings("unchecked") @Override public IntegralType createType(Number value) { return create(value.longValue()); }

    @Override public void writeBinary(MouseDataOutput out) throws IOException             { out.writeVarLong(MouseDataOutputStream.encodeZigZag64(value)); }
}