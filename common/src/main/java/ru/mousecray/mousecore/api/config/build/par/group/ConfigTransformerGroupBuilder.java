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

public interface ConfigTransformerGroupBuilder<T extends CustomType<?>, CONTEXT extends CustomType<?>> extends AbstractConfigChildBuilder {
    ConfigTransformerGroupBuilder<T, CONTEXT> setReplacement(DisplayName name, ConfigVal<T> replacementVal);
    ConfigTransformerGroupBuilder<T, CONTEXT> setReplacement(String displayName, ConfigVal<T> replacementVal);
    ConfigTransformerGroupBuilder<T, CONTEXT> setReplacementKey(String translationKey, ConfigVal<T> replacementVal);
    ConfigTransformerGroupBuilder<T, CONTEXT> setReplacement(ConfigVal<T> replacementVal);
    ConfigTransformerGroupBuilder<T, CONTEXT> configureCondition(DisplayName name);
    ConfigTransformerGroupBuilder<T, CONTEXT> configureCondition(String displayName);
    ConfigTransformerGroupBuilder<T, CONTEXT> configureConditionKey(String translationKey);

    <O extends OtherType<?>> ConfigOtherListBuilder<O, ConfigTransformerGroupBuilder<T, CONTEXT>> configureTargetList(DisplayName name);
    <O extends OtherType<?>> ConfigOtherListBuilder<O, ConfigTransformerGroupBuilder<T, CONTEXT>> configureTargetList(String displayName);
    <O extends OtherType<?>> ConfigOtherListBuilder<O, ConfigTransformerGroupBuilder<T, CONTEXT>> configureTargetListKey(String translationKey);
    <O extends OtherType<?>> ConfigOtherListBuilder<O, ConfigTransformerGroupBuilder<T, CONTEXT>> configureTargetList();

    ConfigListBuilder<ConfigTransformerGroupBuilder<T, CONTEXT>> configureCustomList(DisplayName name);
    ConfigListBuilder<ConfigTransformerGroupBuilder<T, CONTEXT>> configureCustomList(String displayName);
    ConfigListBuilder<ConfigTransformerGroupBuilder<T, CONTEXT>> configureCustomList();
    ConfigListBuilder<ConfigTransformerGroupBuilder<T, CONTEXT>> configureCustomListKey(String translationKey);

    ConfigParameterGroupBuilder<T> buildTransformerGroup();
}