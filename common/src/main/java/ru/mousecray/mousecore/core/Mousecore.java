package ru.mousecray.mousecore.core;

import org.apache.logging.log4j.LogManager;
import ru.mousecray.mousecore.api.log.ConsoleColor;
import ru.mousecray.mousecore.api.log.MouseLogger;
import ru.mousecray.mousecore.api.utils.MouseStaticData;

public final class Mousecore {
    private static Mousecore instance;
    public static Mousecore getInstance() { return instance != null ? instance : (instance = new Mousecore()); }

    private final MouseLogger     logger;
    private final MousecoreConfig config;

    private Mousecore() {
        logger = new MouseLogger(LogManager.getLogger(MouseStaticData.MOUSECORE_MOD_ID), "[${value}]", ConsoleColor.PURPLE);
        config = new MousecoreConfig(MouseStaticData.MOUSECORE_MOD_ID, MouseStaticData.MOUSECORE_MOD_ID, logger);
    }

    public MouseLogger getLogger()     { return logger; }
    public MousecoreConfig getConfig() { return config; }
}