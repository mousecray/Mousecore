/*
 * ******************************************************************************
 *  * Copyright © 2026 mousecray
 *  * Licensed under the GNU Lesser General Public License, Version 3.0
 *  *****************************************************************************
 */

package ru.mousecray.mousecore.api.config.utils;

import ru.mousecray.mousecore.api.DisplayName;
import ru.mousecray.mousecore.api.platform.ConfigTypeFactory;

import javax.annotation.Nonnull;

public interface PredefinedValue<T> {
    @Nonnull
    DisplayName getName();

    T getValue();

    static <T> PredefinedValue<T> create(DisplayName name, T value) {
        return ConfigTypeFactory.getInstance().PREDEFINED_VALUE(name, value);
    }

    static <T> PredefinedValue<T> create(String internalName, String displayName, T value) {
        return create(new DisplayName(internalName, displayName), value);
    }
}