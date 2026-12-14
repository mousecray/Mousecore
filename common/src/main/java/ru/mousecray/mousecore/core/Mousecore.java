package ru.mousecray.mousecore.core;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import org.apache.logging.log4j.LogManager;
import ru.mousecray.mousecore.api.anno.SkipAutoLoad;
import ru.mousecray.mousecore.api.arch.MousecoreMod;
import ru.mousecray.mousecore.api.arch.content.MouseBlock;
import ru.mousecray.mousecore.api.arch.content.MouseItem;
import ru.mousecray.mousecore.api.arch.content.builtin.MouseDamages;
import ru.mousecray.mousecore.api.arch.content.builtin.MouseEffects;
import ru.mousecray.mousecore.api.arch.content.builtin.MousePackets;
import ru.mousecray.mousecore.api.arch.content.builtin.MouseSounds;
import ru.mousecray.mousecore.api.log.ConsoleColor;
import ru.mousecray.mousecore.api.log.LogPrefixes;
import ru.mousecray.mousecore.api.log.MouseLogger;
import ru.mousecray.mousecore.api.platform.PlatformHelper;
import ru.mousecray.mousecore.api.utils.MouseStaticData;
import ru.mousecray.mousecore.core.arch.load.MouseLoadProgress;
import ru.mousecray.mousecore.core.log.Log4jFileColorFilter;

import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

public final class Mousecore {
    private static volatile Mousecore instance;

    private final AtomicBoolean builtinContentRegistered = new AtomicBoolean(false);

    public static Mousecore getInstance() {
        if (instance == null) synchronized (Mousecore.class) { if (instance == null) new Mousecore(); }
        return instance;
    }

    private final MouseLogger         logger;
    private final MousecoreConfigImpl config;

    private Mousecore() {
        instance = this;
        Log4jFileColorFilter.install();

        logger = new MouseLogger(LogManager.getLogger(MouseStaticData.MOUSECORE_MOD_ID), "[${value}]", ConsoleColor.PURPLE);
        logger.startBuffering();

        config = new MousecoreConfigImpl();
        config.initialize(MouseStaticData.MOUSECORE_MOD_ID, logger);

        logger.setColorFilter(config.COLORED_LOGS::isTrue);
        logger.flushBuffer();
    }

    public void registerBuiltinContent() {
        if (!builtinContentRegistered.compareAndSet(false, true)) return;

        PlatformHelper ph = PlatformHelper.getInstance();
        ph.registerSounds(MouseStaticData.MOUSECORE_MOD_ID, MouseSounds::new);
        ph.registerEffects(MouseStaticData.MOUSECORE_MOD_ID, MouseEffects::new);
        ph.registerDamageTypes(MouseStaticData.MOUSECORE_MOD_ID, MouseDamages::new);
        ph.registerPackets(MouseStaticData.MOUSECORE_MOD_ID, MousePackets::new);
    }

    public void instantiateAll(Collection<Class<?>> classes, MouseLogger logger) {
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

    @SuppressWarnings("deprecation")
    public void collect(Consumer<ResourceLocation> blockModels, Consumer<ResourceLocation> itemModels) {
        for (Block block : BuiltInRegistries.BLOCK) {
            if (!(block instanceof MouseBlock mb)) continue;
            ResourceLocation id         = BuiltInRegistries.BLOCK.getKey(block);
            ResourceLocation blockModel = mb.getBlockModelLocation(id);
            if (blockModel != null) blockModels.accept(blockModel);
            ResourceLocation itemModel = mb.getItemModelLocation(id);
            if (itemModel != null) itemModels.accept(itemModel);
        }

        for (Item item : BuiltInRegistries.ITEM) {
            if (!(item instanceof MouseItem mi)) continue;
            ResourceLocation id    = BuiltInRegistries.ITEM.getKey(item);
            ResourceLocation model = mi.getModelLocation(id);
            if (model != null) itemModels.accept(model);
        }
    }


    public MouseLogger getLogger()         { return logger; }
    public MousecoreConfigImpl getConfig() { return config; }
}