/*
 * ******************************************************************************
 *  * Copyright © 2026 mousecray
 *  * Licensed under the GNU Lesser General Public License, Version 3.0
 *  *****************************************************************************
 */

package ru.mousecray.mousecore.core.config.build.val.number;

import ru.mousecray.mousecore.api.anno.MethodReturnsNonnullByDefault;
import ru.mousecray.mousecore.api.config.val.number.ConfigValPercent;
import ru.mousecray.mousecore.api.customtype.values.number.PercentType;
import ru.mousecray.mousecore.core.config.build.par.AbstractConfigChildBuilderImpl;
import ru.mousecray.mousecore.core.config.build.val.base.AbstractConfigNumberValueBuilderImpl;
import ru.mousecray.mousecore.core.config.val.number.ConfigValPercentImpl;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.Objects;
import java.util.function.Consumer;

@MethodReturnsNonnullByDefault
@ParametersAreNonnullByDefault
public final class ConfigPercentBuilderImpl<BUILDER extends AbstractConfigChildBuilderImpl>
        extends AbstractConfigNumberValueBuilderImpl<BUILDER, ConfigValPercent, PercentType, ConfigPercentBuilderImpl<BUILDER>> {
    private ConfigPercentBuilderImpl(BUILDER parBuilder, Consumer<ConfigValPercent> onComplete) {
        super(parBuilder, PercentType.NULL, PercentType.MIN, onComplete);
    }

    public static <BUILDER extends AbstractConfigChildBuilderImpl> ConfigPercentBuilderImpl<BUILDER> create(BUILDER parBuilder, Consumer<ConfigValPercent> onComplete) {
        return new ConfigPercentBuilderImpl<>(Objects.requireNonNull(parBuilder), onComplete);
    }

    public BUILDER buildPercent() {
        onComplete.accept(
                new ConfigValPercentImpl(
                        defaultValue, disabledValue,
                        genRangeContainer(), enableThresholdConfiguration, enableStandardConfiguration,
                        !disableDictionaryThreshold, !disableDictionaryStandard,
                        genDictionaryThreshold(), genDictionaryStandard(),
                        actionIfNotEqualConstraint,
                        genConstraints(),
                        genConfigure()
                )
        );
        return parBuilder;
    }
}