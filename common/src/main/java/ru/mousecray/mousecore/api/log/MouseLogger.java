/*******************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 ******************************************************************************/

package ru.mousecray.mousecore.api.log;

import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.Logger;
import ru.mousecray.mousecore.api.anno.Fast;
import ru.mousecray.mousecore.api.anno.Slowly;
import ru.mousecray.mousecore.api.utils.MouseStrings;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.regex.Pattern;

public class MouseLogger {
    private static final Pattern COLOR_PATTERN = Pattern.compile("\\u001B\\[[;?0-9]*[a-zA-Z]|§[0-9a-fk-orA-FK-OR]");

    private final    List<Runnable> logBuffer = new ArrayList<>();
    private volatile boolean        buffering = false;

    private static volatile BooleanSupplier globalColorFilter = null;
    private volatile        BooleanSupplier colorFilter       = null;

    private final Logger logger;
    private final String prefixPattern;
    private final String prefixColors;

    public MouseLogger(Logger logger, String prefixPattern, ConsoleColor... prefixColors) {
        this.logger = logger;
        this.prefixPattern = prefixPattern;
        this.prefixColors = ConsoleColor.getColorString(prefixColors);
    }

    /**
     * Enables log buffering mode (for the early initialization stage).
     */
    public void startBuffering() { buffering = true; }

    /**
     * Disables buffering and outputs all accumulated logs
     * using the current color settings.
     */
    public void flushBuffer() {
        buffering = false;
        List<Runnable> queued;
        synchronized (logBuffer) {
            queued = new ArrayList<>(logBuffer);
            logBuffer.clear();
        }
        for (Runnable action : queued) action.run();
    }

    /**
     * Sets a color filter for a specific logger instance.
     */
    public void setColorFilter(BooleanSupplier filter) {
        colorFilter = filter;
    }

    /**
     * Sets a global color filter for all MouseLogger instances.
     */
    public static void setGlobalColorFilter(BooleanSupplier filter) {
        globalColorFilter = filter;
    }

    public boolean isColored() {
        if (colorFilter != null) return colorFilter.getAsBoolean();
        if (globalColorFilter != null) return globalColorFilter.getAsBoolean();
        return true;
    }

    /**
     * Fast stripping of color codes from a string.
     * If escape characters are absent, returns the original string without creating a {@link java.util.regex.Matcher}.
     */
    @Fast
    public static String stripColors(String input) {
        if (input == null || input.isEmpty()) return input;
        if (input.indexOf('\u001B') == -1 && input.indexOf('§') == -1) {
            return input;
        }
        return COLOR_PATTERN.matcher(input).replaceAll("");
    }

    @Fast
    public void log(Level level, String prefix, ConsoleColor[] style, Throwable exception, String text, Object... args) {
        if (!logger.isEnabled(level)) return;

        if (buffering && level != Level.FATAL && level != Level.ERROR) {
            String earlyFormatted = (args != null && args.length > 0) ? MouseStrings.format(text, args) : text;
            synchronized (logBuffer) {
                if (buffering) {
                    logBuffer.add(() -> log(level, prefix, style, exception, earlyFormatted));
                    return;
                }
            }
        }

        boolean colored = isColored();
        String  message = (args != null && args.length > 0) ? MouseStrings.format(text, args) : text;

        if (!colored && message != null) {
            message = stripColors(message);
        }

        StringBuilder finalMessage = new StringBuilder();

        if (prefix != null && prefixPattern != null) {
            if (colored) {
                finalMessage.append(prefixColors)
                        .append(prefixPattern.replace("${value}", prefix))
                        .append(ConsoleColor.RESET)
                        .append(" ");
            } else {
                String cleanPrefix = stripColors(prefix);
                finalMessage.append(stripColors(prefixPattern.replace("${value}", cleanPrefix)))
                        .append(" ");
            }
        }

        boolean hasStyle = colored && style != null && style.length > 0;
        if (hasStyle) finalMessage.append(ConsoleColor.getColorString(style));

        finalMessage.append(message);

        if (hasStyle) finalMessage.append(ConsoleColor.RESET);

        if (exception != null) logger.log(level, finalMessage.toString(), exception);
        else logger.log(level, finalMessage.toString());
    }

    @Fast
    public void log(Level level, String prefix, ConsoleColor style, Throwable exception, String text, Object... args) {
        log(level, prefix, style != null ? new ConsoleColor[]{ style } : null, exception, text, args);
    }

    @Fast
    public void info(String text, Object... args) {
        log(Level.INFO, null, (ConsoleColor[]) null, null, text, args);
    }

    @Fast
    public void info(ConsoleColor style, String text, Object... args) {
        log(Level.INFO, null, style, null, text, args);
    }

    @Fast
    public void info(String prefix, ConsoleColor style, String text, Object... args) {
        log(Level.INFO, prefix, style, null, text, args);
    }

    @Fast
    public void info(String prefix, ConsoleColor[] style, String text, Object... args) {
        log(Level.INFO, prefix, style, null, text, args);
    }

    @Fast
    public void debug(String text, Object... args) {
        log(Level.DEBUG, null, (ConsoleColor[]) null, null, text, args);
    }

    @Fast
    public void debug(ConsoleColor style, String text, Object... args) {
        log(Level.DEBUG, null, style, null, text, args);
    }

    @Fast
    public void debug(String prefix, ConsoleColor style, String text, Object... args) {
        log(Level.DEBUG, prefix, style, null, text, args);
    }

    @Fast
    public void debug(String prefix, ConsoleColor[] style, String text, Object... args) {
        log(Level.DEBUG, prefix, style, null, text, args);
    }

    @Fast
    public void warn(String text, Object... args) {
        log(Level.WARN, null, (ConsoleColor[]) null, null, text, args);
    }

    @Fast
    public void warn(ConsoleColor style, String text, Object... args) {
        log(Level.WARN, null, style, null, text, args);
    }

    @Fast
    public void warn(String prefix, ConsoleColor style, String text, Object... args) {
        log(Level.WARN, prefix, style, null, text, args);
    }

    @Fast
    public void warn(String prefix, ConsoleColor[] style, String text, Object... args) {
        log(Level.WARN, prefix, style, null, text, args);
    }

    @Fast
    public void error(String text, Object... args) {
        log(Level.ERROR, null, (ConsoleColor[]) null, null, text, args);
    }

    @Fast
    public void error(ConsoleColor style, String text, Object... args) {
        log(Level.ERROR, null, style, null, text, args);
    }

    @Fast
    public void error(String prefix, ConsoleColor style, String text, Object... args) {
        log(Level.ERROR, prefix, style, null, text, args);
    }

    @Fast
    public void error(String prefix, ConsoleColor[] style, String text, Object... args) {
        log(Level.ERROR, prefix, style, null, text, args);
    }

    @Fast
    public void fatal(String prefix, Throwable throwable) {
        log(Level.FATAL, prefix, (ConsoleColor[]) null, throwable, throwable != null ? throwable.getMessage() : "null");
    }

    @Fast
    public void fatal(Throwable throwable, String text, Object... args) {
        log(Level.FATAL, null, (ConsoleColor[]) null, throwable, text, args);
    }

    @Fast
    public void fatal(String prefix, Throwable throwable, String text, Object... args) {
        log(Level.FATAL, prefix, (ConsoleColor[]) null, throwable, text, args);
    }

    @Fast
    public void fatal(String prefix, ConsoleColor style, Throwable throwable, String text, Object... args) {
        log(Level.FATAL, prefix, style, throwable, text, args);
    }

    @Fast
    public void fatal(String prefix, ConsoleColor[] style, Throwable throwable, String text, Object... args) {
        log(Level.FATAL, prefix, style, throwable, text, args);
    }

    private static final LogBuilder NO_OP = new LogBuilder(null, null) {
        @Override public LogBuilder withStyle(ConsoleColor... style)   { return this; }
        @Override public LogBuilder withPrefix(String prefix)          { return this; }
        @Override public LogBuilder withException(Throwable exception) { return this; }
        @Override public void log(String text, Object... args)         { }
    };

    @Slowly
    public LogBuilder at(Level level) {
        if (!logger.isEnabled(level)) return NO_OP;
        return new LogBuilder(this, level);
    }

    @Slowly public LogBuilder atInfo()             { return at(Level.INFO); }
    @Slowly public LogBuilder atWarn()             { return at(Level.WARN); }
    @Slowly public LogBuilder atError()            { return at(Level.ERROR); }
    @Slowly public LogBuilder atDebug()            { return at(Level.DEBUG); }
    @Slowly public LogBuilder atFatal(Throwable e) { return at(Level.FATAL).withStyle(ConsoleColor.RED_BG).withException(e); }

    public static class LogBuilder {
        private final MouseLogger    parent;
        private final Level          level;
        private       ConsoleColor[] style     = null;
        private       String         prefix    = null;
        private       Throwable      exception = null;

        private LogBuilder(MouseLogger parent, Level level) {
            this.parent = parent;
            this.level = level;
        }

        public LogBuilder withStyle(ConsoleColor... style) {
            this.style = style;
            return this;
        }

        public LogBuilder withPrefix(String prefix) {
            this.prefix = prefix;
            return this;
        }

        public LogBuilder withException(Throwable exception) {
            this.exception = exception;
            return this;
        }

        public void log(String text, Object... args) { parent.log(level, prefix, style, exception, text, args); }
    }
}