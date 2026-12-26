/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.loader.common;

import ru.mousecray.mousecore.api.arch.ctx.common.MouseTriggerContext;

public interface MouseTriggerLoader {
    default void create(MouseTriggerContext ctx) { }
}