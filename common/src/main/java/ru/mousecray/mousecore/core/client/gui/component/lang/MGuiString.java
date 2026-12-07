/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.core.client.gui.component.lang;

import ru.mousecray.mousecore.api.utils.MouseStaticData;

public interface MGuiString {
    static MGuiString EMPTY() { return simple(""); }

    String get();

    static MGuiString simple(String text) {
        return new MSimpleString(text);
    }

    static MGuiString localized(String key, Object... args) {
        return new MLocalizedString(key, args);
    }

    static MGuiString localizedGuiTag(String key, Object... args) {
        return localized("gui." + MouseStaticData.MOUSECORE_MOD_ID + "." + key, args);
    }
}
