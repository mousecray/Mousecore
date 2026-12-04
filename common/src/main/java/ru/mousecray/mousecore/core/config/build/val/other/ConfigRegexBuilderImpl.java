/****************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 *************************************************************************** */

package ru.mousecray.mousecore.core.config.build.val.other;

import ru.mousecray.mousecore.api.anno.MethodReturnsNonnullByDefault;
import ru.mousecray.mousecore.api.config.build.par.AbstractConfigChildBuilder;
import ru.mousecray.mousecore.api.config.build.val.other.ConfigRegexBuilder;
import ru.mousecray.mousecore.api.config.val.other.ConfigValRegex;
import ru.mousecray.mousecore.api.customtype.values.other.RegexType;
import ru.mousecray.mousecore.core.config.build.val.base.AbstractConfigValueBuilderImpl;
import ru.mousecray.mousecore.core.config.val.other.ConfigValRegexImpl;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.Objects;
import java.util.function.Consumer;

@MethodReturnsNonnullByDefault
@ParametersAreNonnullByDefault
public final class ConfigRegexBuilderImpl<BUILDER extends AbstractConfigChildBuilder>
        extends AbstractConfigValueBuilderImpl<BUILDER, ConfigValRegex, RegexType, ConfigRegexBuilder<BUILDER>>
        implements ConfigRegexBuilder<BUILDER> {

    private ConfigRegexBuilderImpl(BUILDER parBuilder, Consumer<ConfigValRegex> onComplete) {
        super(parBuilder, RegexType.MATCH_ALL, RegexType.MATCH_ALL, onComplete);
    }

    public static <BUILDER extends AbstractConfigChildBuilder> ConfigRegexBuilderImpl<BUILDER> create(BUILDER parBuilder, Consumer<ConfigValRegex> onComplete) {
        return new ConfigRegexBuilderImpl<>(Objects.requireNonNull(parBuilder), onComplete);
    }

    @Override public BUILDER buildRegex() {
        onComplete.accept(new ConfigValRegexImpl(defaultValue, disabledValue, null, genConstraints(), genConfigure()));
        return parBuilder;
    }
}