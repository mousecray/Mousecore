/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.config.build.val.list;

import ru.mousecray.mousecore.api.config.build.par.AbstractConfigChildBuilder;
import ru.mousecray.mousecore.api.config.build.val.base.AbstractConfigSimpleListNumberBuilder;
import ru.mousecray.mousecore.api.customtype.NumberType;

public interface ConfigNumberListBuilder<T extends NumberType<?>, BUILDER extends AbstractConfigChildBuilder>
        extends AbstractConfigSimpleListNumberBuilder<BUILDER, T, ConfigNumberListBuilder<T, BUILDER>> {
    BUILDER buildNumberList();
}