/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.core.config.parser.ast;

import ru.mousecray.mousecore.api.anno.MethodReturnsNonnullByDefault;
import ru.mousecray.mousecore.api.config.utils.Constraint.ConstraintConditionType;
import ru.mousecray.mousecore.api.config.utils.Constraint.ConstraintType;
import ru.mousecray.mousecore.core.config.parser.lexer.SourcePosition;

import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import java.util.Objects;

@ParametersAreNonnullByDefault
@MethodReturnsNonnullByDefault
public record MocConstraintNode(
        ConstraintType type,
        ConstraintConditionType conditionType,
        String targetPath,
        @Nullable String rawTargetValue,
        SourcePosition position
) implements MocNode {
    public MocConstraintNode {
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(conditionType, "conditionType");
        Objects.requireNonNull(targetPath, "targetPath");
        Objects.requireNonNull(position, "position");
    }

    @Override public int depth() { return 0; }
}