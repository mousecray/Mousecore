/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.config.build.val;

import ru.mousecray.mousecore.api.config.build.par.AbstractConfigChildBuilder;
import ru.mousecray.mousecore.api.config.build.val.base.AbstractConfigValueBuilder;
import ru.mousecray.mousecore.api.config.val.logic.ConfigValPlusMinus;
import ru.mousecray.mousecore.api.customtype.values.logic.PlusMinusType;

public interface ConfigPlusMinusBuilder<BUILDER extends AbstractConfigChildBuilder> extends AbstractConfigValueBuilder<BUILDER, ConfigValPlusMinus, PlusMinusType, ConfigPlusMinusBuilder<BUILDER>> {
    ConfigPlusMinusBuilder<BUILDER> disableDictionaryThreshold();
    BUILDER buildPlusMinus();
}