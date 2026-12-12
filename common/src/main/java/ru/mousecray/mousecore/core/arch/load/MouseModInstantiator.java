/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.core.arch.load;

import ru.mousecray.mousecore.api.anno.NoAutoLoad;
import ru.mousecray.mousecore.api.arch.MousecoreMod;
import ru.mousecray.mousecore.api.log.LogPrefixes;
import ru.mousecray.mousecore.api.log.MouseLogger;

import java.lang.reflect.Modifier;
import java.util.Collection;

public final class MouseModInstantiator {
    private MouseModInstantiator() { }

    public static void instantiateAll(Collection<Class<?>> classes, MouseLogger logger) {
        logger.atInfo()
                .withPrefix(LogPrefixes.INIT)
                .log("Discovered {0} candidate mod class(es)", classes.size());

        for (Class<?> clazz : classes) {
            if (!MousecoreMod.class.isAssignableFrom(clazz)) {
                logger.atWarn()
                        .withPrefix(LogPrefixes.INIT)
                        .log("Skipping non-MousecoreMod class {0}", clazz.getName());
                continue;
            }
            if (Modifier.isAbstract(clazz.getModifiers())) continue;
            if (clazz.isAnnotationPresent(NoAutoLoad.class)) {
                logger.atDebug()
                        .withPrefix(LogPrefixes.INIT)
                        .log("Skipping class {0} marked with @NoAutoLoad", clazz.getName());
                continue;
            }
            if (MousecoreMod.hasInstance(clazz)) {
                logger.atDebug()
                        .withPrefix(LogPrefixes.INIT)
                        .log("Mod class {0} is already instantiated, skipping duplicate creation", clazz.getName());
                continue;
            }

            try {
                var constructor = clazz.getDeclaredConstructor();
                constructor.setAccessible(true);
                constructor.newInstance();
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