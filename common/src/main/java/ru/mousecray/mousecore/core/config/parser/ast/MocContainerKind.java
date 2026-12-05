/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.core.config.parser.ast;

import ru.mousecray.mousecore.api.anno.MethodReturnsNonnullByDefault;

@MethodReturnsNonnullByDefault
public enum MocContainerKind {
    NONE(""),
    MAP("◫"),         // ◫
    TABLE("▦"),       // ▦
    TUPLE("⧉"),       // ⧉
    EXPRESSION("⅀"),  // ⅀
    TAG("#");         // #

    private final String symbol;

    MocContainerKind(String symbol) { this.symbol = symbol; }
    public String getSymbol()       { return symbol; }

    public static MocContainerKind fromRawValue(String rawVal) {
        if (rawVal.startsWith(MAP.symbol)) return MAP;
        if (rawVal.startsWith(TABLE.symbol)) return TABLE;
        if (rawVal.startsWith(TUPLE.symbol)) return TUPLE;
        if (rawVal.startsWith(EXPRESSION.symbol)) return EXPRESSION;
        if (rawVal.startsWith(TAG.symbol)) return TAG;
        return NONE;
    }
}