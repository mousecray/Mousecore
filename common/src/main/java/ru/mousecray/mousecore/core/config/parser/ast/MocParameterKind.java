/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.core.config.parser.ast;

import ru.mousecray.mousecore.api.anno.MethodReturnsNonnullByDefault;
import ru.mousecray.mousecore.core.config.parser.lexer.MocTokenType;

@MethodReturnsNonnullByDefault
public enum MocParameterKind {
    NORMAL(MocTokenType.PAR_START),                 // ●
    CONDITION(MocTokenType.PAR_CONDITION),           // ◆
    LIST(MocTokenType.PAR_LIST),                     // ▶
    SUB_NORMAL(MocTokenType.PAR_SUB_START),          // ○
    SUB_CONDITION(MocTokenType.PAR_SUB_CONDITION),   // ◇
    SUB_LIST(MocTokenType.PAR_SUB_LIST);            // ▷

    private final MocTokenType tokenType;

    MocParameterKind(MocTokenType tokenType) {
        this.tokenType = tokenType;
    }

    public MocTokenType getTokenType() {
        return tokenType;
    }

    public boolean isSubParameter() {
        return this == SUB_NORMAL || this == SUB_CONDITION || this == SUB_LIST;
    }

    public static MocParameterKind fromToken(MocTokenType token) {
        for (MocParameterKind kind : values()) if (kind.tokenType == token) return kind;
        return NORMAL;
    }
}