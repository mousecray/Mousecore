/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.config.build.val;

import ru.mousecray.mousecore.api.DisplayName;
import ru.mousecray.mousecore.api.config.build.par.AbstractConfigChildBuilder;
import ru.mousecray.mousecore.api.config.utils.Constraint;
import ru.mousecray.mousecore.api.customtype.CustomType;
import ru.mousecray.mousecore.api.customtype.ListType;
import ru.mousecray.mousecore.api.customtype.values.logic.ConditionType;

public interface ConfigConditionBuilder<LIST_COMPONENT_VAL extends CustomType<?>, BUILDER extends AbstractConfigChildBuilder> {
    ConfigConditionBuilder<LIST_COMPONENT_VAL, BUILDER> setDefaultValue(
            ConditionType<ListType<?, LIST_COMPONENT_VAL>, LIST_COMPONENT_VAL> defaultValue
    );
    ConfigConditionBuilder<LIST_COMPONENT_VAL, BUILDER> setDisabledValue(
            ConditionType<ListType<?, LIST_COMPONENT_VAL>, LIST_COMPONENT_VAL> disabledValue
    );
    ConfigConditionBuilder<LIST_COMPONENT_VAL, BUILDER> enableThresholdConfiguration();
    ConfigConditionBuilder<LIST_COMPONENT_VAL, BUILDER> disableDictionaryThreshold();
    ConfigConditionBuilder<LIST_COMPONENT_VAL, BUILDER> disableDictionaryUseList();
    ConfigConditionBuilder<LIST_COMPONENT_VAL, BUILDER> addConfigureValue(
            DisplayName name, ConditionType<ListType<?, LIST_COMPONENT_VAL>, LIST_COMPONENT_VAL> value
    );
    ConfigConditionBuilder<LIST_COMPONENT_VAL, BUILDER> addConfigureValue(
            String internalName, String displayName, ConditionType<ListType<?, LIST_COMPONENT_VAL>, LIST_COMPONENT_VAL> value
    );
    ConfigConditionBuilder<LIST_COMPONENT_VAL, BUILDER> addConfigureValueKey(
            String internalName, String translationKey, ConditionType<ListType<?, LIST_COMPONENT_VAL>, LIST_COMPONENT_VAL> value
    );
    ConfigConditionBuilder<LIST_COMPONENT_VAL, BUILDER> addConfigureValueKey(
            String translationKey, ConditionType<ListType<?, LIST_COMPONENT_VAL>, LIST_COMPONENT_VAL> value
    );
    ConfigConditionBuilder<LIST_COMPONENT_VAL, BUILDER> addConstraint(Constraint value);
    ConfigConditionBuilder<LIST_COMPONENT_VAL, BUILDER> setListPar(String pathToParList);
    BUILDER buildCondition();
}
