/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.core.config.parser.ast;

import ru.mousecray.mousecore.api.anno.MethodReturnsNonnullByDefault;
import ru.mousecray.mousecore.core.config.parser.lexer.SourcePosition;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.Objects;

@ParametersAreNonnullByDefault
@MethodReturnsNonnullByDefault
public record MocDisablerNode(
        String name,
        String rawValue,
        boolean isGroupDisabler, // false = ▢ (section), true = ◎ (group)
        int depth,
        MocMetadata metadata,
        SourcePosition position
) implements MocNode {
    public MocDisablerNode {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(rawValue, "rawValue");
        Objects.requireNonNull(metadata, "metadata");
        Objects.requireNonNull(position, "position");
    }
}