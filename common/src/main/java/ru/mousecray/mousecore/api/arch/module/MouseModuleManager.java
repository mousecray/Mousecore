/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.module;

import ru.mousecray.mousecore.api.VariableValue;
import ru.mousecray.mousecore.api.arch.MousecoreMod;
import ru.mousecray.mousecore.api.error.ModuleDisabledException;
import ru.mousecray.mousecore.api.log.MouseLogger;
import ru.mousecray.mousecore.api.utils.MouseReflection;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public abstract class MouseModuleManager {
    private static final Map<String, String> GLOBAL_BLOCKED_PACKAGES    = new ConcurrentHashMap<>();
    private static final Set<String>         ALLOWED_DESCRIPTOR_CLASSES = ConcurrentHashMap.newKeySet();

    private       String                                         modId;
    private final Map<String, MouseModule>                       modulesById       = new LinkedHashMap<>();
    private final Map<Class<? extends MouseModule>, MouseModule> modulesByClass    = new LinkedHashMap<>();
    private final List<MouseModule>                              activeModules     = new CopyOnWriteArrayList<>();
    private final Set<String>                                    disabledModuleIds = ConcurrentHashMap.newKeySet();

    protected MouseModuleManager() { }

    public String getModId()       { return modId; }

    protected abstract void createModules(MouseModuleContext ctx);

    public void initialize(String modId) {
        this.modId = modId;
        createModules(new ContextImpl());
        activeModules.clear();
        for (MouseModule module : modulesById.values()) {
            ALLOWED_DESCRIPTOR_CLASSES.add(module.getClass().getName());
            if (module.isEnabled()) activeModules.add(module);
            else {
                disabledModuleIds.add(module.getId());
                for (String pkg : module.getPackages()) {
                    if (pkg != null && !pkg.isEmpty()) {
                        String prefix = pkg.endsWith(".") ? pkg : pkg + ".";
                        GLOBAL_BLOCKED_PACKAGES.put(prefix, module.getId());
                    }
                }
            }
        }
    }

    public List<MouseModule> getActiveModules() { return Collections.unmodifiableList(activeModules); }

    public boolean isModuleActive(String id) {
        MouseModule module = modulesById.get(id);
        return module != null && module.isEnabled();
    }

    public boolean isModuleActive(Class<? extends MouseModule> moduleClass) {
        MouseModule module = modulesByClass.get(moduleClass);
        return module != null && module.isEnabled();
    }

    public MouseModule getModule(String id) {
        MouseModule module = modulesById.get(id);
        if (module == null || !module.isEnabled()) throw new ModuleDisabledException(id, "module is disabled or not registered in mod '" + modId + "'");
        return module;
    }

    @SuppressWarnings("unchecked")
    public <M extends MouseModule> M getModule(Class<M> moduleClass) {
        MouseModule module = modulesByClass.get(moduleClass);
        if (module == null || !module.isEnabled()) {
            String id = module != null ? module.getId() : moduleClass.getSimpleName();
            throw new ModuleDisabledException(id, "module is disabled or not registered in mod '" + modId + "'");
        }
        return (M) module;
    }

    public static boolean isClassBlocked(String className) {
        if (className == null || GLOBAL_BLOCKED_PACKAGES.isEmpty()) return false;
        String normalized = className.replace('/', '.');
        if (normalized.startsWith("ru.mousecray.mousecore.") || ALLOWED_DESCRIPTOR_CLASSES.contains(normalized)) return false;
        for (String prefix : GLOBAL_BLOCKED_PACKAGES.keySet()) if (normalized.startsWith(prefix)) return true;
        return false;
    }

    public static void requireClassAllowed(String className) {
        if (className == null || GLOBAL_BLOCKED_PACKAGES.isEmpty()) return;
        String normalized = className.replace('/', '.');
        if (normalized.startsWith("ru.mousecray.mousecore.") || ALLOWED_DESCRIPTOR_CLASSES.contains(normalized)) return;
        for (Map.Entry<String, String> entry : GLOBAL_BLOCKED_PACKAGES.entrySet()) {
            if (normalized.startsWith(entry.getKey())) {
                throw new ModuleDisabledException(entry.getValue(), "class '" + normalized + "' belongs to a disabled module");
            }
        }
    }

    public static void requireClassAllowed(Class<?> clazz) { requireClassAllowed(clazz.getName()); }

    private final class ContextImpl implements MouseModuleContext {
        @Override public String getModId() { return modId; }

        @Override
        public <M extends MouseModule> M createModule(Class<M> moduleClass) {
            MousecoreMod<?>  mod      = MousecoreMod.get(modId);
            MouseLogger      logger   = mod != null ? mod.getLogger() : null;
            VariableValue<M> instance = MouseReflection.newInstance(moduleClass, logger);
            if (!instance.isPresent() || instance.getValue() == null) {
                throw new RuntimeException("Failed to create module instance for class: " + moduleClass.getName());
            }
            return createModule(instance.getValue());
        }

        @Override
        public <M extends MouseModule> M createModule(M module) {
            module.init();
            modulesById.put(module.getId(), module);
            modulesByClass.put(module.getClass(), module);
            return module;
        }

        @Override public boolean isRegistered(String id)                                { return modulesById.containsKey(id); }
        @Override public boolean isRegistered(Class<? extends MouseModule> moduleClass) { return modulesByClass.containsKey(moduleClass); }
    }
}