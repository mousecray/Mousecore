/*
 * ******************************************************************************
 *  * Copyright © 2026 mousecray
 *  * Licensed under the GNU Lesser General Public License, Version 3.0
 *  *****************************************************************************
 */

package ru.mousecray.mousecore.core.config.build.val.number;

import ru.mousecray.mousecore.api.anno.MethodReturnsNonnullByDefault;
import ru.mousecray.mousecore.api.config.build.par.AbstractConfigChildBuilder;
import ru.mousecray.mousecore.api.config.build.val.number.ConfigRandomQuantityBuilder;
import ru.mousecray.mousecore.api.config.val.number.ConfigValRandomQuantity;
import ru.mousecray.mousecore.api.customtype.values.number.IntegralType;
import ru.mousecray.mousecore.api.customtype.values.number.PercentType;
import ru.mousecray.mousecore.api.customtype.values.number.RandomQuantityType;
import ru.mousecray.mousecore.core.config.build.val.base.AbstractConfigNumberValueBuilderImpl;
import ru.mousecray.mousecore.core.config.val.number.ConfigValRandomQuantityImpl;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.Objects;
import java.util.function.Consumer;

@MethodReturnsNonnullByDefault
@ParametersAreNonnullByDefault
public final class ConfigRandomQuantityBuilderImpl<BUILDER extends AbstractConfigChildBuilder>
        extends AbstractConfigNumberValueBuilderImpl<BUILDER, ConfigValRandomQuantity, RandomQuantityType, ConfigRandomQuantityBuilder<BUILDER>>
        implements ConfigRandomQuantityBuilder<BUILDER> {
    private ConfigRandomQuantityBuilderImpl(BUILDER parBuilder, Consumer<ConfigValRandomQuantity> onComplete) {
        super(parBuilder, RandomQuantityType.NULL, RandomQuantityType.MIN, onComplete);
    }

    public static <BUILDER extends AbstractConfigChildBuilder> ConfigRandomQuantityBuilderImpl<BUILDER> create(
            BUILDER parBuilder, Consumer<ConfigValRandomQuantity> onComplete
    ) {
        return new ConfigRandomQuantityBuilderImpl<>(Objects.requireNonNull(parBuilder), onComplete);
    }

    @Override public BUILDER buildRandomQuantity() {
        onComplete.accept(
                new ConfigValRandomQuantityImpl(
                        defaultValue, disabledValue,
                        genRangeContainer(
                                RandomQuantityType.MIN,
                                RandomQuantityType.create(PercentType.MAX, IntegralType.create(1000), IntegralType.create(1000))
                        ),
                        enableThresholdConfiguration, enableStandardConfiguration,
                        !disableDictionaryThreshold, !disableDictionaryStandard,
                        genDictionaryThreshold(), genDictionaryStandard(),
                        actionIfNotEqualConstraint, genConstraints(), genConfigure()
                )
        );
        return parBuilder;
    }
}