/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.core.config.val.number;

import org.apache.commons.lang3.tuple.Pair;
import org.apache.commons.lang3.tuple.Triple;
import ru.mousecray.mousecore.api.DisplayName;
import ru.mousecray.mousecore.api.VariableValue;
import ru.mousecray.mousecore.api.anno.FieldsAreNonnullByDefault;
import ru.mousecray.mousecore.api.anno.MethodReturnsNonnullByDefault;
import ru.mousecray.mousecore.api.config.utils.Constraint;
import ru.mousecray.mousecore.api.config.utils.PredefinedValue;
import ru.mousecray.mousecore.api.config.val.number.ConfigValTime;
import ru.mousecray.mousecore.api.customtype.CustomType;
import ru.mousecray.mousecore.api.customtype.op.CustomArithmetic;
import ru.mousecray.mousecore.api.customtype.range.Range;
import ru.mousecray.mousecore.api.customtype.range.RangeContainer;
import ru.mousecray.mousecore.api.customtype.values.number.TimeType;
import ru.mousecray.mousecore.api.error.ValueFormatException;
import ru.mousecray.mousecore.core.config.val.base.ConfigValNumberImpl;

import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import java.util.List;
import java.util.function.Function;

@FieldsAreNonnullByDefault
@MethodReturnsNonnullByDefault
@ParametersAreNonnullByDefault
public class ConfigValTimeImpl extends ConfigValNumberImpl<TimeType> implements ConfigValTime {
    private static final RangeContainer<TimeType> DEFAULT_RANGE = new RangeContainer<>(Range.of(TimeType.MIN, TimeType.MAX));

    @SafeVarargs
    public ConfigValTimeImpl(
            TimeType defaultValue, TimeType disabledValue,
            @Nullable RangeContainer<TimeType> range,
            boolean enableThresholdConfig, boolean enableStandardConfig,
            boolean useDictionaryThreshold, boolean useDictionaryStandard,
            @Nullable List<Pair<DisplayName, DisplayName>> additionalThreshold,
            @Nullable List<Triple<DisplayName, DisplayName, DisplayName>> additionalStandard,
            @Nullable Function<CustomArithmetic<TimeType>, TimeType> actionIfNotEqualConstraint,
            @Nullable Constraint<? extends CustomType<?>>[] constraints,
            @Nullable PredefinedValue<TimeType>... configureValues
    ) {
        super(
                defaultValue, disabledValue,
                range = range != null ? range : DEFAULT_RANGE,
                "0t/s/m/h/d", actionIfNotEqualConstraint,
                enableThresholdConfig, enableStandardConfig,
                useDictionaryThreshold, useDictionaryStandard,
                range.getMinValue(), TimeType.ZERO, calcStandard(range),
                additionalThreshold, additionalStandard,
                constraints, configureValues
        );
    }

    private static Triple<TimeType, TimeType, TimeType> calcStandard(RangeContainer<TimeType> range) {
        long minT = range.getMinValue().asTicks();
        long maxT = range.getMaxValue().asTicks();
        return Triple.of(
                TimeType.create((long) (minT * 0.75D + maxT * 0.25D)),
                TimeType.create((long) (minT * 0.5D + maxT * 0.5D)),
                TimeType.create((long) (minT * 0.25D + maxT * 0.75D))
        );
    }

    @Override
    protected Triple<TimeType, TimeType, TimeType> getStandardValues() {
        return calcStandard(getRange());
    }

    @Override
    protected VariableValue<TimeType> parseValue(@Nullable String value) {
        try {
            return VariableValue.create(CustomType.parse(TimeType.class, value));
        } catch (ValueFormatException ignore) { return VariableValue.create(); }
    }

    @Override public long getTicks()                                { return getValue().asTicks(); }
    @Override public double getSeconds()                            { return getValue().asSeconds(); }
    @Override public double getMinutes()                            { return getValue().asMinutes(); }
    @Override public double getHours()                              { return getValue().asHours(); }
    @Override public double getDays()                               { return getValue().asDays(); }

    @Override public void setTicks(long ticks)                      { setValue(TimeType.create(ticks)); }
    @Override public void setTime(double value, TimeType.Unit unit) { setValue(TimeType.create(value, unit)); }
    @Override public void setTime(long value, TimeType.Unit unit)   { setValue(TimeType.create(value, unit)); }
}