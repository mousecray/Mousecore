/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.config.build.val.base;

import ru.mousecray.mousecore.api.DisplayName;
import ru.mousecray.mousecore.api.config.build.par.AbstractConfigChildBuilder;
import ru.mousecray.mousecore.api.config.build.val.ConfigCollectionContainerBuilder;
import ru.mousecray.mousecore.api.config.utils.Constraint;
import ru.mousecray.mousecore.api.customtype.CustomType;
import ru.mousecray.mousecore.api.customtype.values.collection.SimpleListType;

public interface AbstractConfigSimpleListBuilder<BUILDER extends AbstractConfigChildBuilder, LIST_COMPONENT_TYPE extends CustomType<?>, SELF extends AbstractConfigSimpleListBuilder<BUILDER, LIST_COMPONENT_TYPE, SELF>> {
    ConfigCollectionContainerBuilder<BUILDER, LIST_COMPONENT_TYPE, SELF> createDefaultValues();
    ConfigCollectionContainerBuilder<BUILDER, LIST_COMPONENT_TYPE, SELF> createDisabledValues();
    SELF addConfigureValue(DisplayName name, SimpleListType<LIST_COMPONENT_TYPE> value);
    SELF addConfigureValue(String internalName, String displayName, SimpleListType<LIST_COMPONENT_TYPE> value);
    SELF addConfigureValueKey(String internalName, String translationKey, SimpleListType<LIST_COMPONENT_TYPE> value);
    SELF addConfigureValueKey(String translationKey, SimpleListType<LIST_COMPONENT_TYPE> value);
    SELF addConstraint(Constraint<?> value);
    SELF setConditional();
    SELF setUnique();
}