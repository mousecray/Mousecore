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
public record MocParameterNode(
        String name,
        String rawValue,
        MocParameterKind kind,
        MocContainerKind containerKind,
        int depth,
        MocMetadata metadata,
        SourcePosition position
) implements MocNode {
    public MocParameterNode {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(rawValue, "rawValue");
        Objects.requireNonNull(kind, "kind");
        Objects.requireNonNull(containerKind, "containerKind");
        Objects.requireNonNull(metadata, "metadata");
        Objects.requireNonNull(position, "position");
    }
}