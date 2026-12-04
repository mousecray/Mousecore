/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.config.build.val.other;

import ru.mousecray.mousecore.api.config.build.par.AbstractConfigChildBuilder;
import ru.mousecray.mousecore.api.config.build.val.base.AbstractConfigValueBuilder;
import ru.mousecray.mousecore.api.config.val.other.ConfigValRegex;
import ru.mousecray.mousecore.api.customtype.values.other.RegexType;

public interface ConfigRegexBuilder<BUILDER extends AbstractConfigChildBuilder>
        extends AbstractConfigValueBuilder<BUILDER, ConfigValRegex, RegexType, ConfigRegexBuilder<BUILDER>> {
    BUILDER buildRegex();
}