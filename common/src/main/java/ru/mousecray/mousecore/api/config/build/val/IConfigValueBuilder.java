/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.config.build.val;

import ru.mousecray.mousecore.api.config.build.par.AbstractConfigChildBuilder;
import ru.mousecray.mousecore.api.config.val.ConfigVal;

public interface IConfigValueBuilder<VAL extends ConfigVal<?>, BUILDER extends AbstractConfigChildBuilder> {
    BUILDER buildValue();
}