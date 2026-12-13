/*******************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 ******************************************************************************/

package ru.mousecray.mousecore;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.forgespi.language.ModFileScanData;
import ru.mousecray.mousecore.api.anno.SkipAutoLoad;
import ru.mousecray.mousecore.api.arch.MousecoreMod;
import ru.mousecray.mousecore.api.log.ConsoleColor;
import ru.mousecray.mousecore.api.log.LogPrefixes;
import ru.mousecray.mousecore.api.utils.MouseStaticData;
import ru.mousecray.mousecore.core.Mousecore;
import ru.mousecray.mousecore.core.arch.load.MouseModInstantiator;
import ru.mousecray.mousecore.event.ForgeClientEvents;
import ru.mousecray.mousecore.event.ForgeModLifecycleEvents;
import ru.mousecray.mousecore.event.ForgePlayerEvents;
import ru.mousecray.mousecore.event.ForgeServerEvents;

import java.lang.reflect.Modifier;
import java.util.HashSet;
import java.util.Set;

@Mod(MouseStaticData.MOUSECORE_MOD_ID)
public class MousecoreForge {
    private static Mousecore mousecore;

    private static IEventBus modBus;
    private static IEventBus forgeBus;

    public MousecoreForge(FMLJavaModLoadingContext context) {
        mousecore = Mousecore.getInstance();

        mousecore.getLogger().atInfo()
                .withPrefix(LogPrefixes.INIT)
                .withStyle(ConsoleColor.GREEN_BG)
                .log("Initialize Forge library");

        modBus = context.getModEventBus();
        forgeBus = MinecraftForge.EVENT_BUS;

        forgeBus.register(new ForgePlayerEvents());
        forgeBus.register(new ForgeServerEvents());

        modBus.register(new ForgeModLifecycleEvents());
        if (FMLEnvironment.dist.isClient()) modBus.register(new ForgeClientEvents());

        var discovered = discoverMods();
        MouseModInstantiator.instantiateAll(discovered, mousecore.getLogger());
    }

    private static Set<Class<?>> discoverMods() {
        Set<Class<?>> result             = new HashSet<>();
        Set<String>   explicitModClasses = new HashSet<>();
        Set<String>   noAutoLoadClasses  = new HashSet<>();

        for (ModFileScanData scan : ModList.get().getAllScanData()) {
            for (ModFileScanData.AnnotationData ad : scan.getAnnotations()) {
                String annotationName = ad.annotationType().getClassName();
                if ("net.minecraftforge.fml.common.Mod".equals(annotationName)) {
                    explicitModClasses.add(ad.clazz().getClassName());
                } else if ("ru.mousecray.mousecore.api.anno.SkipAutoLoad".equals(annotationName)) {
                    noAutoLoadClasses.add(ad.clazz().getClassName());
                }
            }
        }

        ClassLoader cl = MousecoreForge.class.getClassLoader();

        for (ModFileScanData scan : ModList.get().getAllScanData()) {
            for (ModFileScanData.ClassData cd : scan.getClasses()) {
                String className = cd.clazz().getClassName();

                if (noAutoLoadClasses.contains(className) || explicitModClasses.contains(className)) {
                    continue;
                }

                try {
                    Class<?> clazz = Class.forName(className, false, cl);
                    if (Modifier.isAbstract(clazz.getModifiers())) continue;
                    if (clazz.isAnnotationPresent(SkipAutoLoad.class)) continue;
                    if (MousecoreMod.class.isAssignableFrom(clazz)) {
                        result.add(clazz);
                    }
                } catch (Throwable ignored) { }
            }
        }
        return result;
    }

    public static Mousecore getMousecore() { return mousecore; }
    public static IEventBus getModBus()    { return modBus; }
    public static IEventBus getForgeBus()  { return forgeBus; }
}