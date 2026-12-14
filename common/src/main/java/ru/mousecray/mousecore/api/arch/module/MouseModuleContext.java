/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.module;

import java.util.function.Supplier;

public interface MouseModuleContext {
    String getModId();

    <M extends MouseModule> M createModule(Class<M> moduleClass);
    <M extends MouseModule> M createModule(M module);
    default <M extends MouseModule> M createModule(Supplier<M> supplier) {
        return createModule(supplier.get());
    }

    boolean isRegistered(String id);
    boolean isRegistered(Class<? extends MouseModule> moduleClass);
}