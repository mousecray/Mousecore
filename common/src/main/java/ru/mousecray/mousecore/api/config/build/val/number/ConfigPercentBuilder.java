/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.config.build.val.number;

import ru.mousecray.mousecore.api.config.build.par.AbstractConfigChildBuilder;
import ru.mousecray.mousecore.api.config.build.val.base.AbstractConfigNumberValueBuilder;
import ru.mousecray.mousecore.api.config.val.number.ConfigValPercent;
import ru.mousecray.mousecore.api.customtype.values.number.PercentType;

public interface ConfigPercentBuilder<BUILDER extends AbstractConfigChildBuilder>
        extends AbstractConfigNumberValueBuilder<BUILDER, ConfigValPercent, PercentType, ConfigPercentBuilder<BUILDER>> {
    BUILDER buildPercent();
}