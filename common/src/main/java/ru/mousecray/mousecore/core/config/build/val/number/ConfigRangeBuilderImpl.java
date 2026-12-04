/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.core.config.build.val.number;

import ru.mousecray.mousecore.api.anno.MethodReturnsNonnullByDefault;
import ru.mousecray.mousecore.api.config.build.par.AbstractConfigChildBuilder;
import ru.mousecray.mousecore.api.config.build.val.number.ConfigRangeBuilder;
import ru.mousecray.mousecore.api.config.val.number.ConfigValRange;
import ru.mousecray.mousecore.api.customtype.op.CustomArithmetic;
import ru.mousecray.mousecore.api.customtype.range.Range;
import ru.mousecray.mousecore.api.customtype.range.RangeContainer;
import ru.mousecray.mousecore.api.customtype.values.number.DecimalType;
import ru.mousecray.mousecore.api.customtype.values.number.RangeType;
import ru.mousecray.mousecore.core.config.build.val.base.AbstractConfigValueBuilderImpl;
import ru.mousecray.mousecore.core.config.val.number.ConfigValRangeImpl;

import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Function;

@MethodReturnsNonnullByDefault
@ParametersAreNonnullByDefault
public final class ConfigRangeBuilderImpl<BUILDER extends AbstractConfigChildBuilder>
        extends AbstractConfigValueBuilderImpl<BUILDER, ConfigValRange, RangeType, ConfigRangeBuilder<BUILDER>>
        implements ConfigRangeBuilder<BUILDER> {

    private final     List<Range<DecimalType>>                         boundaryRanges = new ArrayList<>();
    private final     List<Range<DecimalType>>                         spanRanges     = new ArrayList<>();
    @Nullable private Function<CustomArithmetic<RangeType>, RangeType> actionIfNotEqualConstraint;

    private ConfigRangeBuilderImpl(BUILDER parBuilder, Consumer<ConfigValRange> onComplete) {
        super(parBuilder, RangeType.ZERO, RangeType.ZERO, onComplete);
    }

    public static <BUILDER extends AbstractConfigChildBuilder> ConfigRangeBuilderImpl<BUILDER> create(
            BUILDER parBuilder, Consumer<ConfigValRange> onComplete
    ) {
        return new ConfigRangeBuilderImpl<>(Objects.requireNonNull(parBuilder), onComplete);
    }

    @Override
    public ConfigRangeBuilderImpl<BUILDER> addValidBoundary(DecimalType min, DecimalType max) {
        boundaryRanges.add(Range.of(Objects.requireNonNull(min), Objects.requireNonNull(max)));
        return this;
    }

    @Override
    public ConfigRangeBuilderImpl<BUILDER> addValidBoundary(double min, double max) {
        return addValidBoundary(DecimalType.create(min), DecimalType.create(max));
    }

    @Override
    public ConfigRangeBuilderImpl<BUILDER> addValidSpan(DecimalType minSpan, DecimalType maxSpan) {
        spanRanges.add(Range.of(Objects.requireNonNull(minSpan), Objects.requireNonNull(maxSpan)));
        return this;
    }

    @Override
    public ConfigRangeBuilderImpl<BUILDER> addValidSpan(double minSpan, double maxSpan) {
        return addValidSpan(DecimalType.create(minSpan), DecimalType.create(maxSpan));
    }

    @Override
    public ConfigRangeBuilderImpl<BUILDER> enableThresholdConfiguration() {
        enableThresholdConfiguration = true;
        return this;
    }

    @Override
    public ConfigRangeBuilderImpl<BUILDER> disableDictionaryThreshold() {
        disableDictionaryThreshold = true;
        return this;
    }

    @Override
    public ConfigRangeBuilderImpl<BUILDER> setActionIfNotEqualConstraint(Function<CustomArithmetic<RangeType>, RangeType> actionIfNotEqualConstraint) {
        this.actionIfNotEqualConstraint = Objects.requireNonNull(actionIfNotEqualConstraint);
        return this;
    }

    @Override
    public BUILDER buildRange() {
        RangeContainer<DecimalType> boundary = boundaryRanges.isEmpty() ? new RangeContainer<>() : new RangeContainer<>(boundaryRanges);
        RangeContainer<DecimalType> span     = spanRanges.isEmpty() ? new RangeContainer<>() : new RangeContainer<>(spanRanges);

        onComplete.accept(
                new ConfigValRangeImpl(
                        defaultValue, disabledValue,
                        span,
                        boundary,
                        enableThresholdConfiguration,
                        !disableDictionaryThreshold,
                        genDictionaryThreshold(),
                        actionIfNotEqualConstraint,
                        genConstraints(), genConfigure()
                )
        );
        return parBuilder;
    }
}