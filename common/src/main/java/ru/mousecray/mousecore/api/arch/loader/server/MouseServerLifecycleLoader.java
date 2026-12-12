/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.loader.server;

import ru.mousecray.mousecore.api.arch.ctx.server.MouseServerLifecycleContext;

public interface MouseServerLifecycleLoader {
    default void create(MouseServerLifecycleContext ctx) { }
}