/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.config.build.val.list;

import ru.mousecray.mousecore.api.config.build.par.AbstractConfigChildBuilder;
import ru.mousecray.mousecore.api.config.build.val.base.AbstractConfigSimpleListBuilder;
import ru.mousecray.mousecore.api.customtype.LogicalType;

public interface ConfigLogicalListBuilder<T extends LogicalType<?>, BUILDER extends AbstractConfigChildBuilder>
        extends AbstractConfigSimpleListBuilder<BUILDER, T, ConfigLogicalListBuilder<T, BUILDER>> {
    BUILDER buildLogicalList();
}