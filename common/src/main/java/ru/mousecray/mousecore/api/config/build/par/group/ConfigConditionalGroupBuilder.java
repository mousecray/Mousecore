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

public interface ConfigConditionalGroupBuilder<VAL extends CustomType<?>, TARGET extends CustomType<?>> extends AbstractConfigChildBuilder {
    ConfigConditionalGroupBuilder<VAL, TARGET> setMainValue(DisplayName name, ConfigVal<VAL> value, VAL fallback);
    ConfigConditionalGroupBuilder<VAL, TARGET> setMainValue(String displayName, ConfigVal<VAL> value, VAL fallback);
    ConfigConditionalGroupBuilder<VAL, TARGET> setMainValueKey(String translationKey, ConfigVal<VAL> value, VAL fallback);
    ConfigConditionalGroupBuilder<VAL, TARGET> setMainValue(ConfigVal<VAL> value, VAL fallback);
    ConfigConditionalGroupBuilder<VAL, TARGET> configureCondition(DisplayName name);
    ConfigConditionalGroupBuilder<VAL, TARGET> configureCondition(String displayName);
    ConfigConditionalGroupBuilder<VAL, TARGET> configureConditionKey(String translationKey);

    <O extends OtherType<?>> ConfigOtherListBuilder<O, ConfigConditionalGroupBuilder<VAL, TARGET>> configureTargetList(DisplayName name);
    <O extends OtherType<?>> ConfigOtherListBuilder<O, ConfigConditionalGroupBuilder<VAL, TARGET>> configureTargetList(String displayName);
    <O extends OtherType<?>> ConfigOtherListBuilder<O, ConfigConditionalGroupBuilder<VAL, TARGET>> configureTargetListKey(String translationKey);
    <O extends OtherType<?>> ConfigOtherListBuilder<O, ConfigConditionalGroupBuilder<VAL, TARGET>> configureTargetList();

    ConfigListBuilder<ConfigConditionalGroupBuilder<VAL, TARGET>> configureCustomList(DisplayName name);
    ConfigListBuilder<ConfigConditionalGroupBuilder<VAL, TARGET>> configureCustomList(String displayName);
    ConfigListBuilder<ConfigConditionalGroupBuilder<VAL, TARGET>> configureCustomList();
    ConfigListBuilder<ConfigConditionalGroupBuilder<VAL, TARGET>> configureCustomListKey(String translationKey);

    ConfigParameterGroupBuilder<VAL> buildConditionGroup();
}