/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.core.config.parser.lexer;

import ru.mousecray.mousecore.api.anno.MethodReturnsNonnullByDefault;

@MethodReturnsNonnullByDefault
public enum MocTokenType {
    HEADER_SCHEMA("⚑"),
    HEADER_LANG("🌏"),

    SECTION_BORDER("│"),
    SECTION_CORNER("└"),
    NEWLINE("\n"),
    EOF(""),

    SECTION_START("■"),
    SECTION_DISABLER("▢"),
    GROUP_START("◉"),
    GROUP_DISABLER("◎"),

    PAR_START("●"),
    PAR_CONDITION("◆"),
    PAR_LIST("▶"),

    PAR_SUB_START("○"),
    PAR_SUB_CONDITION("◇"),
    PAR_SUB_LIST("▷"),

    ARROW("→"),
    COLON(":"),
    GROUP_OPEN("⟪"),
    GROUP_CLOSE("⟫"),

    COMMENT_PREFIX("︙"),

    STATE_FROZEN("❄"),
    STATE_NEW("\uD83D\uDD25"),          //🔥
    STATE_DEPRECATED("☁"),
    STATE_UNUSED("\uD83D\uDCA4"),        //💤
    STATE_EXPERIMENTAL("⚡"),

    IDENTIFIER(""),
    RAW_VALUE("");

    private final String symbol;
    MocTokenType(String symbol) { this.symbol = symbol; }
    public String getSymbol()   { return symbol; }
}