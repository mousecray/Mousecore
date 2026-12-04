/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.config.build.val.vec3;

import ru.mousecray.mousecore.api.config.build.par.AbstractConfigChildBuilder;
import ru.mousecray.mousecore.api.config.build.val.base.AbstractConfigVector3Builder;
import ru.mousecray.mousecore.api.config.val.vec3.ConfigValVector3d;
import ru.mousecray.mousecore.api.customtype.values.number.DecimalType;
import ru.mousecray.mousecore.api.customtype.values.vec3.Vector3dType;

public interface ConfigVector3dBuilder<BUILDER extends AbstractConfigChildBuilder>
        extends AbstractConfigVector3Builder<BUILDER, ConfigValVector3d, DecimalType, Vector3dType, ConfigVector3dBuilder<BUILDER>> {
    BUILDER buildVector3d();
}