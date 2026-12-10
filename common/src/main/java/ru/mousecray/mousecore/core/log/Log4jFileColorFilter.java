/*******************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 ******************************************************************************/

package ru.mousecray.mousecore.core.log;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.core.Appender;
import org.apache.logging.log4j.core.LogEvent;
import org.apache.logging.log4j.core.LoggerContext;
import org.apache.logging.log4j.core.appender.AbstractAppender;
import org.apache.logging.log4j.core.config.Configuration;
import org.apache.logging.log4j.core.config.LoggerConfig;
import org.apache.logging.log4j.core.config.Property;
import org.apache.logging.log4j.core.impl.Log4jLogEvent;
import org.apache.logging.log4j.message.Message;
import org.apache.logging.log4j.message.SimpleMessage;
import ru.mousecray.mousecore.api.log.MouseLogger;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public final class Log4jFileColorFilter {
    private static boolean installed = false;

    private Log4jFileColorFilter() { }

    /**
     * Wraps all Log4j file appenders (latest.log, debug.log),
     * ensuring that ANSI color codes never end up in files on disk.
     */
    public static synchronized void install() {
        if (installed) return;
        installed = true;

        try {
            LoggerContext ctx    = (LoggerContext) LogManager.getContext(false);
            Configuration config = ctx.getConfiguration();

            Map<String, Appender> appenders = new HashMap<>(config.getAppenders());

            for (Map.Entry<String, Appender> entry : appenders.entrySet()) {
                Appender appender = entry.getValue();

                if (isFileAppender(appender)) {
                    AnsiStrippingAppenderWrapper wrapper = new AnsiStrippingAppenderWrapper(appender);
                    wrapper.start();

                    config.getRootLogger().removeAppender(appender.getName());
                    config.getRootLogger().addAppender(wrapper, null, null);

                    for (LoggerConfig lc : config.getLoggers().values()) {
                        if (lc.getAppenders().containsKey(appender.getName())) {
                            lc.removeAppender(appender.getName());
                            lc.addAppender(wrapper, null, null);
                        }
                    }
                }
            }

            ctx.updateLoggers();
        } catch (Throwable ignored) { }
    }

    private static boolean isFileAppender(Appender appender) {
        String name      = appender.getName().toLowerCase(Locale.ROOT);
        String className = appender.getClass().getSimpleName().toLowerCase(Locale.ROOT);
        if (name.contains("console") || name.contains("sysout") || className.contains("console")) return false;
        return name.contains("file") || className.contains("file");
    }

    private static final class AnsiStrippingAppenderWrapper extends AbstractAppender {
        private final Appender delegate;

        private AnsiStrippingAppenderWrapper(Appender delegate) {
            super(delegate.getName(), null, delegate.getLayout(), delegate.ignoreExceptions(), Property.EMPTY_ARRAY);
            this.delegate = delegate;
        }

        @Override
        public void append(LogEvent event) {
            Message msg = event.getMessage();
            if (msg != null) {
                String formatted = msg.getFormattedMessage();
                if (formatted.indexOf('\u001B') != -1 || formatted.indexOf('§') != -1) {
                    LogEvent cleanEvent = new Log4jLogEvent.Builder(event)
                            .setMessage(new SimpleMessage(MouseLogger.stripColors(formatted)))
                            .build();
                    delegate.append(cleanEvent);
                    return;
                }
            }
            delegate.append(event);
        }

        @Override
        public void stop() {
            super.stop();
            delegate.stop();
        }
    }
}