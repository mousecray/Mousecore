/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.config.build.val.number;

import ru.mousecray.mousecore.api.config.build.par.AbstractConfigChildBuilder;
import ru.mousecray.mousecore.api.config.build.val.base.AbstractConfigValueBuilder;
import ru.mousecray.mousecore.api.config.val.number.ConfigValRange;
import ru.mousecray.mousecore.api.customtype.op.CustomArithmetic;
import ru.mousecray.mousecore.api.customtype.values.number.DecimalType;
import ru.mousecray.mousecore.api.customtype.values.number.RangeType;

import java.util.function.Function;

public interface ConfigRangeBuilder<BUILDER extends AbstractConfigChildBuilder>
        extends AbstractConfigValueBuilder<BUILDER, ConfigValRange, RangeType, ConfigRangeBuilder<BUILDER>> {

    ConfigRangeBuilder<BUILDER> addValidBoundary(DecimalType min, DecimalType max);
    ConfigRangeBuilder<BUILDER> addValidBoundary(double min, double max);

    ConfigRangeBuilder<BUILDER> addValidSpan(DecimalType minSpan, DecimalType maxSpan);
    ConfigRangeBuilder<BUILDER> addValidSpan(double minSpan, double maxSpan);

    ConfigRangeBuilder<BUILDER> enableThresholdConfiguration();
    ConfigRangeBuilder<BUILDER> disableDictionaryThreshold();

    ConfigRangeBuilder<BUILDER> setActionIfNotEqualConstraint(Function<CustomArithmetic<RangeType>, RangeType> actionIfNotEqualConstraint);

    BUILDER buildRange();
}