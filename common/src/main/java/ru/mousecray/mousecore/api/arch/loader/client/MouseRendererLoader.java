/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.loader.client;


import ru.mousecray.mousecore.api.arch.ctx.client.MouseRendererContext;

public interface MouseRendererLoader {
    default void create(MouseRendererContext ctx) { }
}