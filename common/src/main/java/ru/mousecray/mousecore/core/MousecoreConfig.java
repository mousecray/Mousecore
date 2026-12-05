/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.core;

public class MousecoreConfig {
    public static final Dump BLOCK_STATE_CACHE            = new Dump();
    public static final Dump BLOCK_STATE_CACHE_DATA       = new Dump();
    public static final Dump ITEM_STATE_CACHE             = new Dump();
    public static final Dump ITEM_STATE_CACHE_DATA        = new Dump();
    public static final Dump ENTITY_STATE_CACHE           = new Dump();
    public static final Dump ENTITY_STATE_CACHE_DATA      = new Dump();
    public static final Dump EFFECT_STATE_CACHE           = new Dump();
    public static final Dump EFFECT_STATE_CACHE_DATA      = new Dump();
    public static final Dump ENCHANTMENT_STATE_CACHE      = new Dump();
    public static final Dump ENCHANTMENT_STATE_CACHE_DATA = new Dump();

    public static class Dump {
        public boolean getBooleanAnyway() {
            return true;
        }
    }
}