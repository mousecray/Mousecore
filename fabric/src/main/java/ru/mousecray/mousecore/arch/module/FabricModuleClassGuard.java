/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.arch.module;

import org.spongepowered.asm.mixin.transformer.IMixinTransformer;
import ru.mousecray.mousecore.api.VariableValue;
import ru.mousecray.mousecore.api.arch.module.MouseModuleManager;
import ru.mousecray.mousecore.api.log.MouseLogger;
import ru.mousecray.mousecore.api.utils.MouseReflection;
import ru.mousecray.mousecore.core.Mousecore;

public final class FabricModuleClassGuard {
    private static volatile boolean installed = false;

    private FabricModuleClassGuard() { }

    public static synchronized void install() {
        if (installed) return;
        MouseLogger logger = Mousecore.getInstance().getLogger();

        ClassLoader cl = FabricModuleClassGuard.class.getClassLoader();
        VariableValue<Object> delegateVal = MouseReflection.getField(
                cl.getClass(), Object.class, "delegate", cl, logger
        );
        if (!delegateVal.isPresent() || delegateVal.getValue() == null) return;

        Object delegate = delegateVal.getValue();
        VariableValue<IMixinTransformer> transformerVal = MouseReflection.getField(
                delegate.getClass(), IMixinTransformer.class, "mixinTransformer", delegate, logger
        );
        if (!transformerVal.isPresent() || transformerVal.getValue() == null) return;

        IMixinTransformer original = transformerVal.getValue();
        IMixinTransformer proxy = MouseReflection.createInterfaceProxy(
                original,
                IMixinTransformer.class,
                (methodName, args) -> {
                    if ("transformClassBytes".equals(methodName) && args != null && args.length >= 1 && args[0] instanceof String className) {
                        MouseModuleManager.requireClassAllowed(className);
                    } else if ("transformClass".equals(methodName) && args != null && args.length >= 2 && args[1] instanceof String className) {
                        MouseModuleManager.requireClassAllowed(className);
                    }
                },
                logger
        );
        if (proxy == null) return;

        if (MouseReflection.setField(delegate.getClass(), IMixinTransformer.class, "mixinTransformer", delegate, proxy, logger)) {
            installed = true;
        }
    }
}