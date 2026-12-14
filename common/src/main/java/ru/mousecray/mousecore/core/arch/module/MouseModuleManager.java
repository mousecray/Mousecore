/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.core.arch.module;

import ru.mousecray.mousecore.api.arch.module.MouseModule;
import ru.mousecray.mousecore.api.error.ModuleDisabledModuleException;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public final class MouseModuleManager {
    private static final Map<String, Map<String, MouseModule>> MOD_MODULES             = new ConcurrentHashMap<>();
    private static final Map<String, List<MouseModule>>        ACTIVE_MODULES          = new ConcurrentHashMap<>();
    private static final Map<String, String>                   PACKAGE_TO_MODULE       = new ConcurrentHashMap<>();
    private static final Set<String>                           DISABLED_GLOBAL_MODULES = ConcurrentHashMap.newKeySet();

    private MouseModuleManager() { }

    public static void register(String modId, MouseModule module) {
        MOD_MODULES.computeIfAbsent(modId, k -> new ConcurrentHashMap<>()).put(module.getId(), module);
        for (String pkg : module.getPackagePrefixes()) {
            PACKAGE_TO_MODULE.put(pkg, module.getId());
        }
    }

    public static void initializeModules(String modId) {
        Map<String, MouseModule> modules = MOD_MODULES.get(modId);
        if (modules == null) return;

        List<MouseModule> activeList = new CopyOnWriteArrayList<>();
        for (MouseModule module : modules.values()) {
            if (module.isEnabled()) {
                activeList.add(module);
            } else {
                DISABLED_GLOBAL_MODULES.add(module.getId());
            }
        }
        ACTIVE_MODULES.put(modId, activeList);
    }

    public static List<MouseModule> getActiveModules(String modId) {
        return ACTIVE_MODULES.getOrDefault(modId, Collections.emptyList());
    }

    public static boolean isModuleActive(String modId, String moduleId) {
        Map<String, MouseModule> modules = MOD_MODULES.get(modId);
        if (modules == null) return false;
        MouseModule module = modules.get(moduleId);
        return module != null && module.isEnabled();
    }

    @SuppressWarnings("unchecked")
    public static <M extends MouseModule> M getModule(String modId, String moduleId) {
        Map<String, MouseModule> modules = MOD_MODULES.get(modId);
        if (modules == null) {
            throw new ModuleDisabledModuleException(moduleId, "no modules registered for mod '" + modId + "'");
        }
        MouseModule module = modules.get(moduleId);
        if (module == null || !module.isEnabled()) {
            throw new ModuleDisabledModuleException(moduleId, "module is disabled or not found in mod '" + modId + "'");
        }
        return (M) module;
    }

    public static void requireActive(String moduleId) {
        if (DISABLED_GLOBAL_MODULES.contains(moduleId)) {
            throw new ModuleDisabledModuleException(moduleId, "direct access to disabled module");
        }
    }

    public static void requireClassAllowed(String className) {
        for (Map.Entry<String, String> entry : PACKAGE_TO_MODULE.entrySet()) {
            if (className.startsWith(entry.getKey())) {
                String moduleId = entry.getValue();
                if (DISABLED_GLOBAL_MODULES.contains(moduleId)) {
                    throw new ModuleDisabledModuleException(moduleId, "class '" + className + "' belongs to a disabled module");
                }
                break;
            }
        }
    }

    public static void requireClassAllowed(Class<?> clazz) {
        requireClassAllowed(clazz.getName());
    }

    public static Class<?> forName(String className) throws ClassNotFoundException {
        requireClassAllowed(className);
        return Class.forName(className);
    }

    public static Class<?> forName(String className, boolean initialize, ClassLoader loader) throws ClassNotFoundException {
        requireClassAllowed(className);
        return Class.forName(className, initialize, loader);
    }
}