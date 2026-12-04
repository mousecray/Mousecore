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
import ru.mousecray.mousecore.api.config.val.number.ConfigValPercent;
import ru.mousecray.mousecore.api.customtype.CustomType;
import ru.mousecray.mousecore.api.customtype.op.CustomArithmetic;
import ru.mousecray.mousecore.api.customtype.range.Range;
import ru.mousecray.mousecore.api.customtype.range.RangeContainer;
import ru.mousecray.mousecore.api.customtype.values.number.PercentType;
import ru.mousecray.mousecore.api.error.ValueFormatException;
import ru.mousecray.mousecore.core.config.val.base.ConfigValNumberImpl;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.List;
import java.util.function.Function;

public class ConfigValPercentImpl extends ConfigValNumberImpl<PercentType> implements ConfigValPercent {
    private static final RangeContainer<PercentType> DEFAULT_RANGE = new RangeContainer<>(Range.of(PercentType.MIN, PercentType.MAX));

    @SafeVarargs
    public ConfigValPercentImpl(
            PercentType defaultValue, PercentType disabledValue,
            @Nullable RangeContainer<PercentType> range,
            boolean enableThresholdConfig, boolean enableStandardConfig,
            boolean useDictionaryThreshold, boolean useDictionaryStandard,
            @Nullable List<Pair<DisplayName, DisplayName>> additionalThreshold,
            @Nullable List<Triple<DisplayName, DisplayName, DisplayName>> additionalStandard,
            @Nullable Function<CustomArithmetic<PercentType>, PercentType> actionIfNotEqualConstraint,
            @Nullable Constraint<? extends CustomType<?>>[] constraints,
            @Nullable PredefinedValue<PercentType>... configureValues
    ) {
        super(
                defaultValue, disabledValue,
                range = range != null ? range : DEFAULT_RANGE,
                "0.0%", actionIfNotEqualConstraint,
                enableThresholdConfig, enableStandardConfig,
                useDictionaryThreshold, useDictionaryStandard,
                range.getMinValue(), PercentType.NULL, calcStandard(range),
                additionalThreshold, additionalStandard,
                constraints, configureValues
        );
    }

    private static Triple<PercentType, PercentType, PercentType> calcStandard(RangeContainer<PercentType> range) {
        PercentType min = range.getMinValue();
        PercentType max = range.getMaxValue();
        return Triple.of(
                PercentType.calcLow(min, max),
                PercentType.calcMedium(min, max),
                PercentType.calcHigh(min, max)
        );
    }

    @Override
    protected Triple<PercentType, PercentType, PercentType> getStandardValues() {
        return calcStandard(getRange());
    }

    @Nonnull @Override
    protected VariableValue<PercentType> parseValue(@Nullable String value) {
        try {
            return VariableValue.create(CustomType.parse(PercentType.class, value));
        } catch (ValueFormatException ignore) { return VariableValue.create(); }
    }

    @Override protected boolean saveRules() { return false; }
}