/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.config.build.val.container;

import ru.mousecray.mousecore.api.config.build.par.AbstractConfigChildBuilder;
import ru.mousecray.mousecore.api.config.build.val.base.AbstractConfigValueBuilder;
import ru.mousecray.mousecore.api.config.val.container.ConfigValMatrix;
import ru.mousecray.mousecore.api.customtype.values.collection.SimpleMatrixType;

public interface ConfigMatrixBuilder<BUILDER extends AbstractConfigChildBuilder>
        extends AbstractConfigValueBuilder<BUILDER, ConfigValMatrix, SimpleMatrixType, ConfigMatrixBuilder<BUILDER>> {
    BUILDER buildMatrix();
}