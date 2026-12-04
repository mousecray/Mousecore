/*
 * ******************************************************************************
 *  * Copyright © 2026 mousecray
 *  * Licensed under the GNU Lesser General Public License, Version 3.0
 *  *****************************************************************************
 */

package ru.mousecray.mousecore.core.config.build.val;

import ru.mousecray.mousecore.api.anno.MethodReturnsNonnullByDefault;
import ru.mousecray.mousecore.api.config.val.logic.ConfigValPlusMinus;
import ru.mousecray.mousecore.api.customtype.op.LogicalOperator;
import ru.mousecray.mousecore.api.customtype.values.logic.PlusMinusType;
import ru.mousecray.mousecore.core.config.build.par.AbstractConfigChildBuilderImpl;
import ru.mousecray.mousecore.core.config.build.val.base.AbstractConfigValueBuilderImpl;
import ru.mousecray.mousecore.core.config.val.logic.ConfigValPlusMinusImpl;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.Objects;
import java.util.function.Consumer;

@MethodReturnsNonnullByDefault
@ParametersAreNonnullByDefault
public final class ConfigPlusMinusBuilderImpl<BUILDER extends AbstractConfigChildBuilderImpl>
        extends AbstractConfigValueBuilderImpl<BUILDER, ConfigValPlusMinus, PlusMinusType, ConfigPlusMinusBuilderImpl<BUILDER>> {
    ConfigPlusMinusBuilderImpl(BUILDER parBuilder, Consumer<ConfigValPlusMinus> onComplete) {
        super(parBuilder, PlusMinusType.TRUE, PlusMinusType.FALSE, onComplete);
    }

    public static <BUILDER extends AbstractConfigChildBuilderImpl> ConfigPlusMinusBuilderImpl<BUILDER> create(
            BUILDER parBuilder, Consumer<ConfigValPlusMinus> onComplete
    ) {
        return new ConfigPlusMinusBuilderImpl<>(Objects.requireNonNull(parBuilder), onComplete);
    }

    @Override
    public ConfigPlusMinusBuilderImpl<BUILDER> setDefaultValue(PlusMinusType defaultValue) {
        super.setDefaultValue(defaultValue);
        if (defaultValue.getLogicPipeline().isSupport(LogicalOperator.Unary.NOT)) {
            disabledValue = defaultValue.getLogicPipeline().not().getCastPipeline().asValue(PlusMinusType.class);
        }
        return this;
    }

    public ConfigPlusMinusBuilderImpl<BUILDER> disableDictionaryThreshold() {
        disableDictionaryThreshold = true;
        return this;
    }

    public BUILDER buildPlusMinus() {
        onComplete.accept(
                new ConfigValPlusMinusImpl(
                        defaultValue, disabledValue,
                        !disableDictionaryThreshold,
                        genConstraints(), genDictionaryThreshold(), genConfigure()
                )
        );
        return parBuilder;
    }
}