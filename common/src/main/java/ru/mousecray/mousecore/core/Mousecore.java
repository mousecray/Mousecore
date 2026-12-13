package ru.mousecray.mousecore.core;

import org.apache.logging.log4j.LogManager;
import ru.mousecray.mousecore.api.log.ConsoleColor;
import ru.mousecray.mousecore.api.log.MouseLogger;
import ru.mousecray.mousecore.api.utils.MouseStaticData;
import ru.mousecray.mousecore.core.log.Log4jFileColorFilter;

public final class Mousecore {
    private static volatile Mousecore instance;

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

        config = new MousecoreConfigImpl(logger);

        logger.setColorFilter(config.COLORED_LOGS::isTrue);
        logger.flushBuffer();
    }

    public MouseLogger getLogger()         { return logger; }
    public MousecoreConfigImpl getConfig() { return config; }
}