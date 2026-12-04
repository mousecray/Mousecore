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
import ru.mousecray.mousecore.api.config.val.number.ConfigValRandomQuantity;
import ru.mousecray.mousecore.api.customtype.CustomType;
import ru.mousecray.mousecore.api.customtype.op.CustomArithmetic;
import ru.mousecray.mousecore.api.customtype.range.Range;
import ru.mousecray.mousecore.api.customtype.range.RangeContainer;
import ru.mousecray.mousecore.api.customtype.values.number.RandomQuantityType;
import ru.mousecray.mousecore.api.error.ValueFormatException;
import ru.mousecray.mousecore.core.config.val.base.ConfigValNumberImpl;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.List;
import java.util.function.Function;

public class ConfigValRandomQuantityImpl extends ConfigValNumberImpl<RandomQuantityType> implements ConfigValRandomQuantity {
    private static final RangeContainer<RandomQuantityType> DEFAULT_RANGE = new RangeContainer<>(Range.of(RandomQuantityType.MIN, RandomQuantityType.MAX));

    @SafeVarargs
    public ConfigValRandomQuantityImpl(
            RandomQuantityType defaultValue, RandomQuantityType disabledValue,
            @Nullable RangeContainer<RandomQuantityType> range,
            boolean enableThresholdConfig, boolean enableStandardConfig,
            boolean useDictionaryThreshold, boolean useDictionaryStandard,
            @Nullable List<Pair<DisplayName, DisplayName>> additionalThreshold,
            @Nullable List<Triple<DisplayName, DisplayName, DisplayName>> additionalStandard,
            @Nullable Function<CustomArithmetic<RandomQuantityType>, RandomQuantityType> actionIfNotEqualConstraint,
            @Nullable Constraint<? extends CustomType<?>>[] constraints,
            @Nullable PredefinedValue<RandomQuantityType>... configureValues
    ) {
        super(
                defaultValue, disabledValue,
                range = range != null ? range : DEFAULT_RANGE,
                "0-0:0.0%", actionIfNotEqualConstraint,
                enableThresholdConfig, enableStandardConfig,
                useDictionaryThreshold, useDictionaryStandard,
                range.getMinValue(), RandomQuantityType.NULL, calcStandard(range),
                additionalThreshold, additionalStandard,
                constraints, configureValues
        );
    }

    private static Triple<RandomQuantityType, RandomQuantityType, RandomQuantityType> calcStandard(RangeContainer<RandomQuantityType> range) {
        RandomQuantityType min = range.getMinValue();
        RandomQuantityType max = range.getMaxValue();
        return Triple.of(
                RandomQuantityType.calcLow(min, max),
                RandomQuantityType.calcMedium(min, max),
                RandomQuantityType.calcHigh(min, max)
        );
    }

    @Override
    protected Triple<RandomQuantityType, RandomQuantityType, RandomQuantityType> getStandardValues() {
        return calcStandard(getRange());
    }

    @Nonnull @Override
    protected VariableValue<RandomQuantityType> parseValue(@Nullable String value) {
        try {
            return VariableValue.create(CustomType.parse(RandomQuantityType.class, value));
        } catch (ValueFormatException ignore) { return VariableValue.create(); }
    }
}