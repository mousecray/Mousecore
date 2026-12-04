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
import ru.mousecray.mousecore.api.config.utils.Constraint;
import ru.mousecray.mousecore.api.config.utils.PredefinedValue;
import ru.mousecray.mousecore.api.config.val.number.ConfigValIntegral;
import ru.mousecray.mousecore.api.customtype.CustomType;
import ru.mousecray.mousecore.api.customtype.op.CustomArithmetic;
import ru.mousecray.mousecore.api.customtype.range.Range;
import ru.mousecray.mousecore.api.customtype.range.RangeContainer;
import ru.mousecray.mousecore.api.customtype.values.number.IntegralType;
import ru.mousecray.mousecore.api.error.ValueFormatException;
import ru.mousecray.mousecore.core.config.val.base.ConfigValNumberImpl;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.List;
import java.util.function.Function;

public class ConfigValIntegralImpl extends ConfigValNumberImpl<IntegralType> implements ConfigValIntegral {
    private static final RangeContainer<IntegralType> DEFAULT_RANGE = new RangeContainer<>(Range.of(IntegralType.MIN, IntegralType.MAX));

    @SafeVarargs
    public ConfigValIntegralImpl(
            IntegralType defaultValue, IntegralType disabledValue,
            @Nullable RangeContainer<IntegralType> range,
            boolean enableThresholdConfig, boolean enableStandardConfig,
            boolean useDictionaryThreshold, boolean useDictionaryStandard,
            @Nullable List<Pair<DisplayName, DisplayName>> additionalThreshold,
            @Nullable List<Triple<DisplayName, DisplayName, DisplayName>> additionalStandard,
            @Nullable Function<CustomArithmetic<IntegralType>, IntegralType> actionIfNotEqualConstraint,
            @Nullable Constraint<? extends CustomType<?>>[] constraints,
            @Nullable PredefinedValue<IntegralType>... configureValues
    ) {
        super(
                defaultValue, disabledValue,
                range = range != null ? range : DEFAULT_RANGE,
                null, actionIfNotEqualConstraint,
                enableThresholdConfig, enableStandardConfig,
                useDictionaryThreshold, useDictionaryStandard,
                range.getMinValue(), IntegralType.NULL, calcStandard(range),
                additionalThreshold, additionalStandard,
                constraints, configureValues
        );
    }

    private static Triple<IntegralType, IntegralType, IntegralType> calcStandard(RangeContainer<IntegralType> range) {
        IntegralType min = range.getMinValue();
        IntegralType max = range.getMaxValue();
        return Triple.of(
                IntegralType.calcLow(min, max),
                IntegralType.calcMedium(min, max),
                IntegralType.calcHigh(min, max)
        );
    }

    @Override
    protected Triple<IntegralType, IntegralType, IntegralType> getStandardValues() {
        return calcStandard(getRange());
    }

    @Nonnull @Override
    protected VariableValue<IntegralType> parseValue(@Nullable String value) {
        try {
            return VariableValue.create(CustomType.parse(IntegralType.class, value));
        } catch (ValueFormatException ignore) { return VariableValue.create(); }
    }

    @Override protected boolean saveRules() { return false; }
}