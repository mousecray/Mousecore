/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.error;

public class ModuleDisabledModuleException extends RuntimeException {
    public ModuleDisabledModuleException(String message)                 { super(message); }
    public ModuleDisabledModuleException(String moduleId, String reason) { super("Module '" + moduleId + "' is disabled and cannot be accessed: " + reason); }
}