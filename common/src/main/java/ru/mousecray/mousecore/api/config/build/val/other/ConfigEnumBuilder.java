/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.config.build.val.other;

import ru.mousecray.mousecore.api.config.build.par.AbstractConfigChildBuilder;
import ru.mousecray.mousecore.api.config.build.val.base.AbstractConfigValueBuilder;
import ru.mousecray.mousecore.api.config.val.other.ConfigValEnum;
import ru.mousecray.mousecore.api.customtype.values.other.EnumType;

public interface ConfigEnumBuilder<E extends Enum<E>, BUILDER extends AbstractConfigChildBuilder>
        extends AbstractConfigValueBuilder<BUILDER, ConfigValEnum<E>, EnumType<E>, ConfigEnumBuilder<E, BUILDER>> {
    BUILDER buildEnum();
}