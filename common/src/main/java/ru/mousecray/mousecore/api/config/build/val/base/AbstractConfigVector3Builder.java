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
import ru.mousecray.mousecore.api.customtype.Vector3Type;

public interface AbstractConfigVector3Builder<BUILDER extends AbstractConfigChildBuilder, CONFIG_VAL_TYPE extends ConfigVal, N extends NumberType<?>, VAL_TYPE extends Vector3Type<N, VAL_TYPE>, SELF extends AbstractConfigVector3Builder<BUILDER, CONFIG_VAL_TYPE, N, VAL_TYPE, SELF>> extends AbstractConfigValueBuilder<BUILDER, CONFIG_VAL_TYPE, VAL_TYPE, SELF> {
    SELF addValidRangeX(N min, N max);
    SELF addValidRangeY(N min, N max);
    SELF addValidRangeZ(N min, N max);
}