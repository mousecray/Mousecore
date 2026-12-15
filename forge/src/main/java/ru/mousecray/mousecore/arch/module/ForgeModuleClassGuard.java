/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.arch.module;

import cpw.mods.modlauncher.Launcher;
import cpw.mods.modlauncher.serviceapi.ILaunchPluginService;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.ClassNode;
import ru.mousecray.mousecore.api.VariableValue;
import ru.mousecray.mousecore.api.arch.module.MouseModuleManager;
import ru.mousecray.mousecore.api.log.MouseLogger;
import ru.mousecray.mousecore.api.utils.MouseReflection;
import ru.mousecray.mousecore.core.Mousecore;

import java.util.EnumSet;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class ForgeModuleClassGuard {
    private static final    String  PLUGIN_NAME = "mousecore_module_guard";
    private static volatile boolean installed   = false;

    private ForgeModuleClassGuard() { }

    @SuppressWarnings("unchecked")
    public static synchronized void install() {
        if (installed) return;
        MouseLogger logger = Mousecore.getInstance().getLogger();

        Launcher launcher = Launcher.INSTANCE;
        if (launcher == null) return;

        VariableValue<Object> launchPluginsVal = MouseReflection.getField(
                launcher.getClass(), Object.class, "launchPlugins", launcher, logger
        );
        if (!launchPluginsVal.isPresent() || launchPluginsVal.getValue() == null) return;

        Object launchPlugins = launchPluginsVal.getValue();
        VariableValue<Map> pluginsVal = MouseReflection.getField(
                launchPlugins.getClass(), Map.class, "plugins", launchPlugins, logger
        );
        if (!pluginsVal.isPresent() || pluginsVal.getValue() == null) return;

        Map<String, ILaunchPluginService> current = (Map<String, ILaunchPluginService>) pluginsVal.getValue();
        if (current.containsKey(PLUGIN_NAME)) {
            installed = true;
            return;
        }

        Map<String, ILaunchPluginService> updated = new ConcurrentHashMap<>(current);
        updated.put(PLUGIN_NAME, new GuardLaunchPlugin());
        if (MouseReflection.setField(launchPlugins.getClass(), Map.class, "plugins", launchPlugins, updated, logger)) {
            installed = true;
        }
    }

    private static final class GuardLaunchPlugin implements ILaunchPluginService {
        private static final EnumSet<Phase> BEFORE = EnumSet.of(Phase.BEFORE);
        private static final EnumSet<Phase> NONE   = EnumSet.noneOf(Phase.class);

        @Override public String name() { return PLUGIN_NAME; }

        @Override
        public EnumSet<Phase> handlesClass(Type classType, boolean isEmpty) {
            if (!isEmpty && MouseModuleManager.isClassBlocked(classType.getClassName())) return BEFORE;
            return NONE;
        }

        @Override
        public int processClassWithFlags(Phase phase, ClassNode classNode, Type classType, String reason) {
            MouseModuleManager.requireClassAllowed(classType.getClassName());
            return ComputeFlags.NO_REWRITE;
        }
    }
}