/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.config.build.val.other;

import ru.mousecray.mousecore.api.config.build.par.AbstractConfigChildBuilder;
import ru.mousecray.mousecore.api.config.build.val.base.AbstractConfigValueBuilder;
import ru.mousecray.mousecore.api.config.val.other.ConfigValExpression;
import ru.mousecray.mousecore.api.customtype.values.other.ExpressionType;

public interface ConfigExpressionBuilder<BUILDER extends AbstractConfigChildBuilder>
        extends AbstractConfigValueBuilder<BUILDER, ConfigValExpression, ExpressionType, ConfigExpressionBuilder<BUILDER>> {
    ConfigExpressionBuilder<BUILDER> addAllowedVariable(String varName);
    BUILDER buildExpression();
}