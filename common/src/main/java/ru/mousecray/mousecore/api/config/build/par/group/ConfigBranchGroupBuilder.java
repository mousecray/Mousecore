/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.config.build.par.group;

import ru.mousecray.mousecore.api.DisplayName;
import ru.mousecray.mousecore.api.config.build.par.AbstractConfigChildBuilder;
import ru.mousecray.mousecore.api.config.build.val.ConfigListBuilder;
import ru.mousecray.mousecore.api.config.build.val.list.ConfigOtherListBuilder;
import ru.mousecray.mousecore.api.config.val.ConfigVal;
import ru.mousecray.mousecore.api.customtype.CustomType;
import ru.mousecray.mousecore.api.customtype.OtherType;

public interface ConfigBranchGroupBuilder<VAL extends CustomType<?>, TARGET extends CustomType<?>> extends AbstractConfigChildBuilder {
    ConfigBranchGroupBuilder<VAL, TARGET> setValues(
            DisplayName matchName, ConfigVal<VAL> matchVal,
            DisplayName elseName, ConfigVal<VAL> elseVal
    );
    ConfigBranchGroupBuilder<VAL, TARGET> setValues(
            String matchDisplayName, ConfigVal<VAL> matchVal,
            String elseDisplayName, ConfigVal<VAL> elseVal
    );
    ConfigBranchGroupBuilder<VAL, TARGET> setValuesKey(
            String matchTranslationKey, ConfigVal<VAL> matchVal,
            String elseTranslationKey, ConfigVal<VAL> elseVal
    );
    ConfigBranchGroupBuilder<VAL, TARGET> setValues(ConfigVal<VAL> matchVal, ConfigVal<VAL> elseVal);
    ConfigBranchGroupBuilder<VAL, TARGET> configureCondition(DisplayName name);
    ConfigBranchGroupBuilder<VAL, TARGET> configureCondition(String displayName);
    ConfigBranchGroupBuilder<VAL, TARGET> configureConditionKey(String translationKey);

    <O extends OtherType<?>> ConfigOtherListBuilder<O, ConfigBranchGroupBuilder<VAL, TARGET>> configureTargetList(DisplayName name);
    <O extends OtherType<?>> ConfigOtherListBuilder<O, ConfigBranchGroupBuilder<VAL, TARGET>> configureTargetList(String displayName);
    <O extends OtherType<?>> ConfigOtherListBuilder<O, ConfigBranchGroupBuilder<VAL, TARGET>> configureTargetListKey(String translationKey);
    <O extends OtherType<?>> ConfigOtherListBuilder<O, ConfigBranchGroupBuilder<VAL, TARGET>> configureTargetList();

    ConfigListBuilder<ConfigBranchGroupBuilder<VAL, TARGET>> configureCustomList(DisplayName name);
    ConfigListBuilder<ConfigBranchGroupBuilder<VAL, TARGET>> configureCustomList(String displayName);
    ConfigListBuilder<ConfigBranchGroupBuilder<VAL, TARGET>> configureCustomList();
    ConfigListBuilder<ConfigBranchGroupBuilder<VAL, TARGET>> configureCustomListKey(String translationKey);

    ConfigParameterGroupBuilder<VAL> buildBranchGroup();
}