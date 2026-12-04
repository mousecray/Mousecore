/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.config.build.val.base;

import ru.mousecray.mousecore.api.config.build.par.AbstractConfigChildBuilder;
import ru.mousecray.mousecore.api.config.val.ConfigVal;
import ru.mousecray.mousecore.api.customtype.NumberType;
import ru.mousecray.mousecore.api.customtype.op.CustomArithmetic;

import java.util.function.Function;

public interface AbstractConfigNumberValueBuilder<BUILDER extends AbstractConfigChildBuilder, CONFIG_VAL_TYPE extends ConfigVal, VAL_TYPE extends NumberType<?>, SELF extends AbstractConfigNumberValueBuilder<BUILDER, CONFIG_VAL_TYPE, VAL_TYPE, SELF>> extends AbstractConfigValueBuilder<BUILDER, CONFIG_VAL_TYPE, VAL_TYPE, SELF> {
    SELF addValidRange(VAL_TYPE minValue, VAL_TYPE maxValue);
    SELF enableThresholdConfiguration();
    SELF enableStandardConfiguration();
    SELF disableDictionaryThreshold();
    SELF disableDictionaryStandard();
    SELF setActionIfNotEqualConstraint(Function<CustomArithmetic<VAL_TYPE>, VAL_TYPE> actionIfNotEqualConstraint);
}