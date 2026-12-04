/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.config.build.val.list;

import ru.mousecray.mousecore.api.config.build.par.AbstractConfigChildBuilder;
import ru.mousecray.mousecore.api.config.build.val.base.AbstractConfigSimpleListBuilder;
import ru.mousecray.mousecore.api.customtype.NumberType;
import ru.mousecray.mousecore.api.customtype.Vector3Type;

public interface ConfigVector3ListBuilder<N extends NumberType<?>, T extends Vector3Type<N, T>, BUILDER extends AbstractConfigChildBuilder>
        extends AbstractConfigSimpleListBuilder<BUILDER, T, ConfigVector3ListBuilder<N, T, BUILDER>> {
    ConfigVector3ListBuilder<N, T, BUILDER> addValidRangeX(N min, N max);
    ConfigVector3ListBuilder<N, T, BUILDER> addValidRangeY(N min, N max);
    ConfigVector3ListBuilder<N, T, BUILDER> addValidRangeZ(N min, N max);
    BUILDER buildVector3List();
}