/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.config.build.val.base;

import ru.mousecray.mousecore.api.DisplayName;
import ru.mousecray.mousecore.api.config.build.par.AbstractConfigChildBuilder;
import ru.mousecray.mousecore.api.config.utils.Constraint;
import ru.mousecray.mousecore.api.config.val.ConfigVal;
import ru.mousecray.mousecore.api.customtype.CustomType;

public interface AbstractConfigValueBuilder<BUILDER extends AbstractConfigChildBuilder, CONFIG_VAL_TYPE extends ConfigVal, VAL_TYPE extends CustomType<?>, SELF extends AbstractConfigValueBuilder<BUILDER, CONFIG_VAL_TYPE, VAL_TYPE, SELF>> {
    SELF setDefaultValue(VAL_TYPE defaultValue);
    SELF setDisabledValue(VAL_TYPE disabledValue);
    SELF addConfigureValue(DisplayName name, VAL_TYPE value);
    SELF addConfigureValue(String internalName, String displayName, VAL_TYPE value);
    SELF addConfigureValueKey(String internalName, String translationKey, VAL_TYPE value);
    SELF addConfigureValueKey(String translationKey, VAL_TYPE value);
    SELF addConstraint(Constraint value);
}