/*
 * ******************************************************************************
 *  * Copyright © 2026 mousecray
 *  * Licensed under the GNU Lesser General Public License, Version 3.0
 *  *****************************************************************************
 */

package ru.mousecray.mousecore.core.config.build.val.base;

import ru.mousecray.mousecore.api.config.build.par.AbstractConfigChildBuilder;
import ru.mousecray.mousecore.api.config.build.val.base.AbstractConfigNumberValueBuilder;
import ru.mousecray.mousecore.api.config.val.ConfigVal;
import ru.mousecray.mousecore.api.customtype.NumberType;
import ru.mousecray.mousecore.api.customtype.op.CustomArithmetic;
import ru.mousecray.mousecore.api.customtype.range.Range;
import ru.mousecray.mousecore.api.customtype.range.RangeContainer;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Function;

public abstract class AbstractConfigNumberValueBuilderImpl<
        BUILDER extends AbstractConfigChildBuilder,
        CONFIG_VAL_TYPE extends ConfigVal,
        VAL_TYPE extends NumberType<?>,
        SELF extends AbstractConfigNumberValueBuilder<BUILDER, CONFIG_VAL_TYPE, VAL_TYPE, SELF>
        >
        extends AbstractConfigValueBuilderImpl<BUILDER, CONFIG_VAL_TYPE, VAL_TYPE, SELF>
        implements AbstractConfigNumberValueBuilder<BUILDER, CONFIG_VAL_TYPE, VAL_TYPE, SELF> {
    protected final List<Range<VAL_TYPE>>                          range = new ArrayList<>();
    protected       Function<CustomArithmetic<VAL_TYPE>, VAL_TYPE> actionIfNotEqualConstraint;

    protected AbstractConfigNumberValueBuilderImpl(BUILDER parBuilder, VAL_TYPE defaultValue, VAL_TYPE disabledValue, Consumer<CONFIG_VAL_TYPE> onComplete) {
        super(parBuilder, defaultValue, disabledValue, onComplete);
    }

    @Override public SELF addValidRange(VAL_TYPE minValue, VAL_TYPE maxValue) {
        range.add(Range.of(Objects.requireNonNull(minValue), Objects.requireNonNull(maxValue)));
        disabledValue = minValue;
        return self();
    }

    @Override public SELF enableThresholdConfiguration() {
        enableThresholdConfiguration = true;
        return self();
    }

    @Override public SELF enableStandardConfiguration() {
        enableStandardConfiguration = true;
        return self();
    }

    @Override public SELF disableDictionaryThreshold() {
        disableDictionaryThreshold = true;
        return self();
    }

    @Override public SELF disableDictionaryStandard() {
        disableDictionaryStandard = true;
        return self();
    }

    @Override public SELF setActionIfNotEqualConstraint(Function<CustomArithmetic<VAL_TYPE>, VAL_TYPE> actionIfNotEqualConstraint) {
        Objects.requireNonNull(actionIfNotEqualConstraint);
        this.actionIfNotEqualConstraint = actionIfNotEqualConstraint;
        return self();
    }

    protected RangeContainer<VAL_TYPE> genRangeContainer(VAL_TYPE min, VAL_TYPE max) {
        return range.isEmpty()
                ? (min == null || max == null
                ? null
                : new RangeContainer<>(
                Range.of(
                        min,
                        max
                )))
                : new RangeContainer<>(range);
    }

    protected RangeContainer<VAL_TYPE> genRangeContainer() { return genRangeContainer(null, null); }
}