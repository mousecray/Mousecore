/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.config.build.par.group;

import ru.mousecray.mousecore.api.customtype.CustomType;

public interface IConfigCustomParGroupBuilder<VAL extends CustomType<?>, BUILDER extends ConfigParameterGroupBuilder<VAL>> {
    BUILDER buildGroup();
}