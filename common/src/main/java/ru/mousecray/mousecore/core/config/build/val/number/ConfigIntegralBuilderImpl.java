/*
 * ******************************************************************************
 *  * Copyright © 2026 mousecray
 *  * Licensed under the GNU Lesser General Public License, Version 3.0
 *  *****************************************************************************
 */

package ru.mousecray.mousecore.core.config.build.val.number;

import ru.mousecray.mousecore.api.anno.MethodReturnsNonnullByDefault;
import ru.mousecray.mousecore.api.config.build.par.AbstractConfigChildBuilder;
import ru.mousecray.mousecore.api.config.build.val.number.ConfigIntegralBuilder;
import ru.mousecray.mousecore.api.config.val.number.ConfigValIntegral;
import ru.mousecray.mousecore.api.customtype.values.number.IntegralType;
import ru.mousecray.mousecore.core.config.build.val.base.AbstractConfigNumberValueBuilderImpl;
import ru.mousecray.mousecore.core.config.val.number.ConfigValIntegralImpl;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.Objects;
import java.util.function.Consumer;

@MethodReturnsNonnullByDefault
@ParametersAreNonnullByDefault
public final class ConfigIntegralBuilderImpl<BUILDER extends AbstractConfigChildBuilder>
        extends AbstractConfigNumberValueBuilderImpl<BUILDER, ConfigValIntegral, IntegralType, ConfigIntegralBuilder<BUILDER>>
        implements ConfigIntegralBuilder<BUILDER> {
    private ConfigIntegralBuilderImpl(BUILDER parBuilder, Consumer<ConfigValIntegral> onComplete) {
        super(parBuilder, IntegralType.NULL, IntegralType.MIN, onComplete);
    }

    public static <BUILDER extends AbstractConfigChildBuilder> ConfigIntegralBuilderImpl<BUILDER> create(BUILDER parBuilder, Consumer<ConfigValIntegral> onComplete) {
        return new ConfigIntegralBuilderImpl<>(Objects.requireNonNull(parBuilder), onComplete);
    }

    @Override public BUILDER buildInteger() {
        onComplete.accept(
                new ConfigValIntegralImpl(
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