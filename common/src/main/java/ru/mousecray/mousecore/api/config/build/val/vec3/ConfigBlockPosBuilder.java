/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.config.build.val.vec3;

import ru.mousecray.mousecore.api.config.build.par.AbstractConfigChildBuilder;
import ru.mousecray.mousecore.api.config.build.val.base.AbstractConfigVector3Builder;
import ru.mousecray.mousecore.api.config.val.vec3.ConfigValBlockPos;
import ru.mousecray.mousecore.api.customtype.values.number.IntegralType;
import ru.mousecray.mousecore.api.customtype.values.vec3.BlockPosType;

public interface ConfigBlockPosBuilder<BUILDER extends AbstractConfigChildBuilder>
        extends AbstractConfigVector3Builder<BUILDER, ConfigValBlockPos, IntegralType, BlockPosType, ConfigBlockPosBuilder<BUILDER>> {
    BUILDER buildBlockPos();
}