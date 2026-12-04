/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.config.build.struct;

import ru.mousecray.mousecore.api.DisplayName;
import ru.mousecray.mousecore.api.config.build.par.AbstractConfigChildBuilder;
import ru.mousecray.mousecore.api.config.utils.Constraint;
import ru.mousecray.mousecore.api.customtype.values.logic.PlusMinusType;

public interface ConfigDisablerBuilder<BUILDER extends AbstractConfigChildBuilder> {
    ConfigDisablerBuilder<BUILDER> setDefaultValue(PlusMinusType defaultValue);
    ConfigDisablerBuilder<BUILDER> setDisabledValue(PlusMinusType disabledValue);
    ConfigDisablerBuilder<BUILDER> disableDictionaryThreshold();
    ConfigDisablerBuilder<BUILDER> addConfigureValue(DisplayName name, PlusMinusType value);
    ConfigDisablerBuilder<BUILDER> addConfigureValue(String internalName, String displayName, PlusMinusType value);
    ConfigDisablerBuilder<BUILDER> addConfigureValueKey(String internalName, String translationKey, PlusMinusType value);
    ConfigDisablerBuilder<BUILDER> addConfigureValueKey(String translationKey, PlusMinusType value);
    ConfigDisablerBuilder<BUILDER> addConstraint(Constraint value);
    BUILDER buildDisabler();
}
