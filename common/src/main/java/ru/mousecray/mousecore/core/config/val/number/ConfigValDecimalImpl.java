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
import ru.mousecray.mousecore.api.config.val.number.ConfigValDecimal;
import ru.mousecray.mousecore.api.customtype.CustomType;
import ru.mousecray.mousecore.api.customtype.op.CustomArithmetic;
import ru.mousecray.mousecore.api.customtype.range.Range;
import ru.mousecray.mousecore.api.customtype.range.RangeContainer;
import ru.mousecray.mousecore.api.customtype.values.number.DecimalType;
import ru.mousecray.mousecore.api.error.ValueFormatException;
import ru.mousecray.mousecore.core.config.val.base.ConfigValNumberImpl;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.List;
import java.util.function.Function;

public class ConfigValDecimalImpl extends ConfigValNumberImpl<DecimalType> implements ConfigValDecimal {
    private static final RangeContainer<DecimalType> DEFAULT_RANGE = new RangeContainer<>(Range.of(DecimalType.MIN, DecimalType.MAX));

    @SafeVarargs
    public ConfigValDecimalImpl(
            DecimalType defaultValue, DecimalType disabledValue,
            @Nullable RangeContainer<DecimalType> range,
            boolean enableThresholdConfig, boolean enableStandardConfig,
            boolean useDictionaryThreshold, boolean useDictionaryStandard,
            @Nullable List<Pair<DisplayName, DisplayName>> additionalThreshold,
            @Nullable List<Triple<DisplayName, DisplayName, DisplayName>> additionalStandard,
            @Nullable Function<CustomArithmetic<DecimalType>, DecimalType> actionIfNotEqualConstraint,
            @Nullable Constraint<? extends CustomType<?>>[] constraints,
            @Nullable PredefinedValue<DecimalType>... configureValues
    ) {
        super(
                defaultValue, disabledValue,
                range = range != null ? range : DEFAULT_RANGE,
                null, actionIfNotEqualConstraint,
                enableThresholdConfig, enableStandardConfig,
                useDictionaryThreshold, useDictionaryStandard,
                range.getMinValue(), DecimalType.NULL, calcStandard(range),
                additionalThreshold, additionalStandard,
                constraints, configureValues
        );
    }

    private static Triple<DecimalType, DecimalType, DecimalType> calcStandard(RangeContainer<DecimalType> range) {
        DecimalType min = range.getMinValue();
        DecimalType max = range.getMaxValue();
        return Triple.of(
                DecimalType.calcLow(min, max),
                DecimalType.calcMedium(min, max),
                DecimalType.calcHigh(min, max)
        );
    }

    @Override
    protected Triple<DecimalType, DecimalType, DecimalType> getStandardValues() {
        return calcStandard(getRange());
    }

    @Nonnull @Override
    protected VariableValue<DecimalType> parseValue(@Nullable String value) {
        try {
            return VariableValue.create(CustomType.parse(DecimalType.class, value));
        } catch (ValueFormatException ignore) { return VariableValue.create(); }
    }

    @Override protected boolean saveRules() { return false; }
}