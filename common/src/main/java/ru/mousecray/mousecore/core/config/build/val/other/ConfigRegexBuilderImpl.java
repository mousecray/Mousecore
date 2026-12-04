/****************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 *************************************************************************** */

package ru.mousecray.mousecore.core.config.build.val.other;

import ru.mousecray.mousecore.api.anno.MethodReturnsNonnullByDefault;
import ru.mousecray.mousecore.api.config.val.other.ConfigValRegex;
import ru.mousecray.mousecore.api.customtype.values.other.RegexType;
import ru.mousecray.mousecore.core.config.build.par.AbstractConfigChildBuilderImpl;
import ru.mousecray.mousecore.core.config.build.val.base.AbstractConfigValueBuilderImpl;
import ru.mousecray.mousecore.core.config.val.other.ConfigValRegexImpl;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.Objects;
import java.util.function.Consumer;

@MethodReturnsNonnullByDefault
@ParametersAreNonnullByDefault
public final class ConfigRegexBuilderImpl<BUILDER extends AbstractConfigChildBuilderImpl>
        extends AbstractConfigValueBuilderImpl<BUILDER, ConfigValRegex, RegexType, ConfigRegexBuilderImpl<BUILDER>> {

    private ConfigRegexBuilderImpl(BUILDER parBuilder, Consumer<ConfigValRegex> onComplete) {
        super(parBuilder, RegexType.MATCH_ALL, RegexType.MATCH_ALL, onComplete);
    }

    public static <BUILDER extends AbstractConfigChildBuilderImpl> ConfigRegexBuilderImpl<BUILDER> create(BUILDER parBuilder, Consumer<ConfigValRegex> onComplete) {
        return new ConfigRegexBuilderImpl<>(Objects.requireNonNull(parBuilder), onComplete);
    }

    public BUILDER buildRegex() {
        onComplete.accept(new ConfigValRegexImpl(defaultValue, disabledValue, null, genConstraints(), genConfigure()));
        return parBuilder;
    }
}