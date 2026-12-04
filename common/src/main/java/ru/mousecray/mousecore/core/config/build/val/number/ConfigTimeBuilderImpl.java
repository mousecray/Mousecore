/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.core.config.build.val.number;

import ru.mousecray.mousecore.api.anno.MethodReturnsNonnullByDefault;
import ru.mousecray.mousecore.api.config.val.number.ConfigValTime;
import ru.mousecray.mousecore.api.customtype.values.number.TimeType;
import ru.mousecray.mousecore.core.config.build.par.AbstractConfigChildBuilderImpl;
import ru.mousecray.mousecore.core.config.build.val.base.AbstractConfigNumberValueBuilderImpl;
import ru.mousecray.mousecore.core.config.val.number.ConfigValTimeImpl;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.Objects;
import java.util.function.Consumer;

@MethodReturnsNonnullByDefault
@ParametersAreNonnullByDefault
public final class ConfigTimeBuilderImpl<BUILDER extends AbstractConfigChildBuilderImpl>
        extends AbstractConfigNumberValueBuilderImpl<BUILDER, ConfigValTime, TimeType, ConfigTimeBuilderImpl<BUILDER>> {

    private ConfigTimeBuilderImpl(BUILDER parBuilder, Consumer<ConfigValTime> onComplete) {
        super(parBuilder, TimeType.ZERO, TimeType.ZERO, onComplete);
    }

    public static <BUILDER extends AbstractConfigChildBuilderImpl> ConfigTimeBuilderImpl<BUILDER> create(BUILDER parBuilder, Consumer<ConfigValTime> onComplete) {
        return new ConfigTimeBuilderImpl<>(Objects.requireNonNull(parBuilder), onComplete);
    }

    public BUILDER buildTime() {
        onComplete.accept(
                new ConfigValTimeImpl(
                        defaultValue, disabledValue,
                        genRangeContainer(), enableThresholdConfiguration, enableStandardConfiguration,
                        !disableDictionaryThreshold, !disableDictionaryStandard,
                        genDictionaryThreshold(), genDictionaryStandard(),
                        actionIfNotEqualConstraint,
                        genConstraints(), genConfigure()
                )
        );
        return parBuilder;
    }
}