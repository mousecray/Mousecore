/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.config.build.val.base;

import ru.mousecray.mousecore.api.config.build.par.AbstractConfigChildBuilder;
import ru.mousecray.mousecore.api.customtype.NumberType;

public interface AbstractConfigSimpleListNumberBuilder<BUILDER extends AbstractConfigChildBuilder, LIST_COMPONENT_TYPE extends NumberType<?>, SELF extends AbstractConfigSimpleListNumberBuilder<BUILDER, LIST_COMPONENT_TYPE, SELF>> extends AbstractConfigSimpleListBuilder<BUILDER, LIST_COMPONENT_TYPE, SELF> {
    SELF addValidRange(LIST_COMPONENT_TYPE minValue, LIST_COMPONENT_TYPE maxValue);
}