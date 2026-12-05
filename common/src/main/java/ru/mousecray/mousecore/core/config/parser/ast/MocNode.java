/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.core.config.parser.ast;

import ru.mousecray.mousecore.api.anno.MethodReturnsNonnullByDefault;
import ru.mousecray.mousecore.core.config.parser.lexer.SourcePosition;

@MethodReturnsNonnullByDefault
public interface MocNode {
    /**
     * Returns the position of the node's first token in the source code file.
     *
     * @return the source position of the first token
     */
    SourcePosition position();

    /**
     * Returns the nesting level (depth) determined by the {@code '│'} guide lines.
     *
     * @return the nesting depth
     */
    int depth();
}