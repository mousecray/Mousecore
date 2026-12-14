/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.error;

public class IllegalModuleStateException extends RuntimeException {
    public IllegalModuleStateException(String message) { super(message); }
}