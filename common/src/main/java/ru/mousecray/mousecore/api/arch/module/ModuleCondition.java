/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.module;

import ru.mousecray.mousecore.api.platform.PlatformHelper;

import java.util.function.BooleanSupplier;

@FunctionalInterface
public interface ModuleCondition {
    boolean test();

    static ModuleCondition always()                     { return () -> true; }
    static ModuleCondition never()                      { return () -> false; }
    static ModuleCondition of(BooleanSupplier supplier) { return supplier::getAsBoolean; }
    static ModuleCondition modLoaded(String modId)      { return () -> PlatformHelper.getInstance().isModLoaded(modId); }
    
    default ModuleCondition and(ModuleCondition other)  { return () -> test() && other.test(); }
    default ModuleCondition or(ModuleCondition other)   { return () -> test() || other.test(); }
    default ModuleCondition negate()                    { return () -> !test(); }
}