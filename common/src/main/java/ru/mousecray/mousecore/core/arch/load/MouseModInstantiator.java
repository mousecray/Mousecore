/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.core.arch.load;

import ru.mousecray.mousecore.api.anno.SkipAutoLoad;
import ru.mousecray.mousecore.api.arch.MousecoreMod;
import ru.mousecray.mousecore.api.log.LogPrefixes;
import ru.mousecray.mousecore.api.log.MouseLogger;

import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public final class MouseModInstantiator {
    private MouseModInstantiator() { }

    public static void instantiateAll(Collection<Class<?>> classes, MouseLogger logger) {
        List<Class<?>> validMods = new ArrayList<>();
        for (Class<?> clazz : classes) {
            if (!MousecoreMod.class.isAssignableFrom(clazz)) continue;
            if (Modifier.isAbstract(clazz.getModifiers())) continue;
            if (clazz.isAnnotationPresent(SkipAutoLoad.class)) continue;
            if (MousecoreMod.hasInstance(clazz)) continue;
            validMods.add(clazz);
        }

        logger.atInfo()
                .withPrefix(LogPrefixes.INIT)
                .log("Discovered {0} Mousecore mod(s) to instantiate", validMods.size());

        MouseLoadProgress.setCoreSteps(Math.max(1, validMods.size()));

        for (Class<?> clazz : validMods) {
            try {
                var constructor = clazz.getDeclaredConstructor();
                constructor.setAccessible(true);
                constructor.newInstance();
                MouseLoadProgress.incrementCoreStep();
                logger.atInfo()
                        .withPrefix(LogPrefixes.INIT)
                        .log("Successfully initialized Mousecore mod: {0}", clazz.getName());
            } catch (NoSuchMethodException e) {
                logger.atError()
                        .withPrefix(LogPrefixes.INIT)
                        .log("Mod class {0} must have a no-args constructor!", clazz.getName());
                throw new RuntimeException("Missing no-args constructor in " + clazz.getName(), e);
            } catch (ReflectiveOperationException e) {
                logger.atError()
                        .withPrefix(LogPrefixes.INIT)
                        .log("Failed to instantiate Mousecore mod {0}", clazz.getName());
                throw new RuntimeException("Failed to instantiate Mousecore mod: " + clazz.getName(), e);
            }
        }
    }
}