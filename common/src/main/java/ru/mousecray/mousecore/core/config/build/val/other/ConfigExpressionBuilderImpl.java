/****************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 *************************************************************************** */

package ru.mousecray.mousecore.core.config.build.val.other;

import ru.mousecray.mousecore.api.anno.MethodReturnsNonnullByDefault;
import ru.mousecray.mousecore.api.config.val.other.ConfigValExpression;
import ru.mousecray.mousecore.api.customtype.values.other.ExpressionType;
import ru.mousecray.mousecore.core.config.build.par.AbstractConfigChildBuilderImpl;
import ru.mousecray.mousecore.core.config.build.val.base.AbstractConfigValueBuilderImpl;
import ru.mousecray.mousecore.core.config.val.other.ConfigValExpressionImpl;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.function.Consumer;

@MethodReturnsNonnullByDefault
@ParametersAreNonnullByDefault
public final class ConfigExpressionBuilderImpl<BUILDER extends AbstractConfigChildBuilderImpl>
        extends AbstractConfigValueBuilderImpl<BUILDER, ConfigValExpression, ExpressionType, ConfigExpressionBuilderImpl<BUILDER>> {

    private final Set<String> allowedVariables = new HashSet<>();

    private ConfigExpressionBuilderImpl(BUILDER parBuilder, Consumer<ConfigValExpression> onComplete) {
        super(parBuilder, ExpressionType.ZERO, ExpressionType.ZERO, onComplete);
    }

    public static <BUILDER extends AbstractConfigChildBuilderImpl> ConfigExpressionBuilderImpl<BUILDER> create(BUILDER parBuilder, Consumer<ConfigValExpression> onComplete) {
        return new ConfigExpressionBuilderImpl<>(Objects.requireNonNull(parBuilder), onComplete);
    }

    public ConfigExpressionBuilderImpl<BUILDER> addAllowedVariable(String varName) {
        allowedVariables.add(Objects.requireNonNull(varName));
        return this;
    }

    public BUILDER buildExpression() {
        onComplete.accept(
                new ConfigValExpressionImpl(
                        allowedVariables, defaultValue, disabledValue, null,
                        genConstraints(), genConfigure()
                )
        );
        return parBuilder;
    }
}