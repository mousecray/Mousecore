/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.config.build.val;

import ru.mousecray.mousecore.api.config.build.par.AbstractConfigChildBuilder;
import ru.mousecray.mousecore.api.config.build.val.base.AbstractConfigSimpleListBuilder;
import ru.mousecray.mousecore.api.customtype.CustomType;

public interface ConfigCollectionContainerBuilder<BUILDER extends AbstractConfigChildBuilder, LIST_COMPONENT_TYPE extends CustomType<?>, LIST_BUILDER extends AbstractConfigSimpleListBuilder<BUILDER, LIST_COMPONENT_TYPE, LIST_BUILDER>> {
    ConfigCollectionContainerBuilder<BUILDER, LIST_COMPONENT_TYPE, LIST_BUILDER> putValue(LIST_COMPONENT_TYPE value);
    ConfigCollectionContainerBuilder<BUILDER, LIST_COMPONENT_TYPE, LIST_BUILDER> putValue(LIST_COMPONENT_TYPE value, boolean isAnti);
    ConfigCollectionContainerBuilder<BUILDER, LIST_COMPONENT_TYPE, LIST_BUILDER> putValues(LIST_COMPONENT_TYPE... values);
    LIST_BUILDER buildContainer();
}