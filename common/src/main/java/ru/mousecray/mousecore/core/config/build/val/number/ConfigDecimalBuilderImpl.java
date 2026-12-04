/*
 * ******************************************************************************
 *  * Copyright © 2026 mousecray
 *  * Licensed under the GNU Lesser General Public License, Version 3.0
 *  *****************************************************************************
 */

package ru.mousecray.mousecore.core.config.build.val.number;

import ru.mousecray.mousecore.api.anno.MethodReturnsNonnullByDefault;
import ru.mousecray.mousecore.api.config.build.par.AbstractConfigChildBuilder;
import ru.mousecray.mousecore.api.config.build.val.number.ConfigDecimalBuilder;
import ru.mousecray.mousecore.api.config.val.number.ConfigValDecimal;
import ru.mousecray.mousecore.api.customtype.values.number.DecimalType;
import ru.mousecray.mousecore.core.config.build.val.base.AbstractConfigNumberValueBuilderImpl;
import ru.mousecray.mousecore.core.config.val.number.ConfigValDecimalImpl;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.Objects;
import java.util.function.Consumer;

@MethodReturnsNonnullByDefault
@ParametersAreNonnullByDefault
public final class ConfigDecimalBuilderImpl<BUILDER extends AbstractConfigChildBuilder>
        extends AbstractConfigNumberValueBuilderImpl<BUILDER, ConfigValDecimal, DecimalType, ConfigDecimalBuilder<BUILDER>>
        implements ConfigDecimalBuilder<BUILDER> {
    private ConfigDecimalBuilderImpl(BUILDER parBuilder, Consumer<ConfigValDecimal> onComplete) {
        super(parBuilder, DecimalType.NULL, DecimalType.MIN, onComplete);
    }

    public static <BUILDER extends AbstractConfigChildBuilder> ConfigDecimalBuilderImpl<BUILDER> create(BUILDER parBuilder, Consumer<ConfigValDecimal> onComplete) {
        return new ConfigDecimalBuilderImpl<>(Objects.requireNonNull(parBuilder), onComplete);
    }

    @Override public BUILDER buildDecimal() {
        onComplete.accept(
                new ConfigValDecimalImpl(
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