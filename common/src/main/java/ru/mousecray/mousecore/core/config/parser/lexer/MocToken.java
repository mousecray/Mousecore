/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.core.config.parser.lexer;

import ru.mousecray.mousecore.api.anno.MethodReturnsNonnullByDefault;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.Objects;

@ParametersAreNonnullByDefault
@MethodReturnsNonnullByDefault
public record MocToken(MocTokenType type, String text, SourcePosition position) {
    public MocToken {
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(text, "text");
        Objects.requireNonNull(position, "position");
    }

    public boolean is(MocTokenType expected) {
        return type == expected;
    }

    @Override public String toString() { return "Token[" + type + " '" + text + "' at " + position + "]"; }
}