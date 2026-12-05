/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */
package ru.mousecray.mousecore.config;

import ru.mousecray.mousecore.api.config.utils.ConfigLang;
import ru.mousecray.mousecore.api.config.utils.Constraint;
import ru.mousecray.mousecore.api.config.val.number.ConfigValDecimal;
import ru.mousecray.mousecore.api.config.val.other.ConfigValString;
import ru.mousecray.mousecore.api.customtype.values.number.DecimalType;
import ru.mousecray.mousecore.api.customtype.values.other.StringType;
import ru.mousecray.mousecore.api.platform.ConfigTypeFactory;
import ru.mousecray.mousecore.api.platform.PlatformHelper;
import ru.mousecray.mousecore.core.config.build.MouseConfigBuilderImpl;
import ru.mousecray.mousecore.core.config.build.par.ConfigParameterBuilderImpl;
import ru.mousecray.mousecore.core.config.build.val.ConfigStringBuilderImpl;
import ru.mousecray.mousecore.core.config.build.val.number.ConfigDecimalBuilderImpl;
import ru.mousecray.mousecore.core.config.utils.ConstraintImpl;

import javax.annotation.Nonnull;
import java.io.File;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;

@SuppressWarnings({ "ConstantValue", "JavaReflectionMemberAccess", "ResultOfMethodCallIgnored" })
public final class TestHarness {
    public static final String TEST_DIR = "build/mousecore_full_tests";

    private static boolean initialized    = false;
    private static String  currentSuite   = "UnknownSuite";
    private static String  currentSection = "UnknownSection";

    private static int totalSections  = 0;
    private static int passedSections = 0;
    private static int totalChecks    = 0;

    private record Failure(String suite, String section, String location, Throwable error) { }

    private static final List<Failure> FAILURES = new ArrayList<>();

    private TestHarness() { }

    public static void beginSuite(String suiteName) {
        currentSuite = suiteName;
        System.out.println("\n=== " + suiteName + " ===");
    }

    public static void resetCounters() {
        totalSections = 0;
        passedSections = 0;
        totalChecks = 0;
        FAILURES.clear();
    }

    public static int printReportAndGetExitCode() {
        System.out.println("\n========================================");
        System.out.println("TEST REPORT");
        System.out.println("  Sections: " + passedSections + "/" + totalSections + " passed");
        System.out.println("  Checks:   " + (totalChecks - FAILURES.size()) + "/" + totalChecks + " passed");
        System.out.println("  Failures: " + FAILURES.size());
        System.out.println("========================================");

        if (FAILURES.isEmpty()) {
            System.out.println("ALL MOUSECONFIG TESTS PASSED!");
            return 0;
        }

        for (int i = 0; i < FAILURES.size(); i++) {
            Failure f = FAILURES.get(i);
            System.err.println("\n[" + (i + 1) + "] " + f.suite() + " -> " + f.section() + " (" + f.location() + ")");
            if (f.error() instanceof AssertionError) {
                System.err.println("    AssertionError: " + f.error().getMessage());
            } else {
                StringWriter sw = new StringWriter();
                f.error().printStackTrace(new PrintWriter(sw));
                System.err.println(sw.toString().indent(4));
            }
        }
        return 1;
    }

    public static void ensureBootstrap() {
        if (!initialized) {
            setupTestPlatformHelper();
            try {
                net.minecraft.SharedConstants.tryDetectVersion();
                net.minecraft.server.Bootstrap.bootStrap();
            } catch (Throwable ignored) { }
            initialized = true;
        }
    }

    private static void setupTestPlatformHelper() {
        try {
            PlatformHelper testHelper = new PlatformHelper() {
                @Override public String getPlatformName()           { return "Test"; }
                @Override public boolean isModLoaded(String modId)  { return false; }
                @Override public boolean isDevelopmentEnvironment() { return true; }
                @Override public String getEnvironmentName()        { return "TestEnvironment"; }
                @Override public boolean isClientSide()             { return true; }
                @Override public boolean isServerRunning()          { return false; }
                @Override public boolean isOnClientThread()         { return true; }
                @Override public boolean isOnServerThread()         { return false; }
                @Override public boolean executeOnClient(Runnable task) {
                    task.run();
                    return true;
                }
                @Override public boolean executeOnServer(Runnable task) {
                    task.run();
                    return true;
                }
                @Nonnull @Override public String getGameLocale() {
                    return "";
                }
                @Nonnull @Override public ConfigLang getGameLanguage() { return ConfigLang.EN_US; }
            };

            boolean set = false;
            for (Field f : PlatformHelper.class.getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers()) && PlatformHelper.class.isAssignableFrom(f.getType())) {
                    f.setAccessible(true);
                    f.set(null, testHelper);
                    set = true;
                    break;
                }
            }
            if (!set) {
                Field f = PlatformHelper.class.getDeclaredField("instance");
                f.setAccessible(true);
                f.set(null, testHelper);
            }
        } catch (Throwable ignored) { }
    }

    public static Constraint.Builder constraintBuilder() {
        try {
            ConfigTypeFactory factory = ConfigTypeFactory.getInstance();
            if (factory != null) {
                Constraint.Builder b = factory.CONSTRAINT_BUILDER();
                if (b != null) return b;
            }
        } catch (Throwable ignored) { }
        return new ConstraintImpl.BuilderImpl();
    }

    public static ConfigValDecimal buildDecimalVal(
            MouseConfigBuilderImpl root, double def, double dis, double min, double max
    ) {
        AtomicReference<ConfigValDecimal> ref    = new AtomicReference<>();
        ConfigParameterBuilderImpl        tmpPar = root.createParameter("_tmp", "_tmp", "_tmp");
        ConfigDecimalBuilderImpl.create(tmpPar, ref::set)
                .addValidRange(DecimalType.create(min), DecimalType.create(max))
                .setDefaultValue(DecimalType.create(def))
                .setDisabledValue(DecimalType.create(dis))
                .buildDecimal();
        return ref.get();
    }

    public static ConfigValString buildStringVal(MouseConfigBuilderImpl root, String def, String dis) {
        AtomicReference<ConfigValString> ref    = new AtomicReference<>();
        ConfigParameterBuilderImpl       tmpPar = root.createParameter("_tmp", "_tmp", "_tmp");
        ConfigStringBuilderImpl.create(tmpPar, ref::set)
                .setDefaultValue(StringType.create(def))
                .setDisabledValue(StringType.create(dis))
                .buildString();
        return ref.get();
    }

    public static void cleanDir(String path) {
        File dir = new File(path);
        if (dir.exists()) deleteRecursive(dir);
    }

    private static void deleteRecursive(File f) {
        File[] children = f.listFiles();
        if (children != null) {
            for (File c : children) deleteRecursive(c);
        }
        f.delete();
    }

    public static void section(String title, ThrowingRunnable body) {
        currentSection = title;
        totalSections++;
        int failuresBefore = FAILURES.size();
        System.out.println("  -> Testing: " + title);
        try {
            body.run();
        } catch (Throwable t) {
            totalChecks++;
            recordFailure(t);
        }
        int added = FAILURES.size() - failuresBefore;
        if (added == 0) {
            passedSections++;
            System.out.println("     [OK]");
        } else {
            System.out.println("     [FAIL x" + added + "]");
        }
    }

    public static void assertTrue(boolean cond, String msg) {
        totalChecks++;
        if (!cond) recordFailure(new AssertionError(msg));
    }

    public static void assertFalse(boolean cond, String msg) {
        totalChecks++;
        if (cond) recordFailure(new AssertionError(msg));
    }

    public static boolean assertNotNull(Object obj, String msg) {
        totalChecks++;
        if (obj == null) {
            recordFailure(new AssertionError(msg));
            return false;
        }
        return true;
    }

    public static void assertEquals(Object expected, Object actual, String msg) {
        totalChecks++;
        if (!Objects.equals(expected, actual)) {
            recordFailure(new AssertionError(msg + " (expected=" + expected + ", actual=" + actual + ")"));
        }
    }

    public static void assertClose(double expected, double actual, double eps, String msg) {
        totalChecks++;
        if (Math.abs(expected - actual) > eps) {
            recordFailure(new AssertionError(msg + " (expected=" + expected + ", actual=" + actual + ")"));
        }
    }

    public static void assertThrows(Class<? extends Throwable> expectedEx, ThrowingRunnable action, String msg) {
        totalChecks++;
        try {
            action.run();
        } catch (Throwable t) {
            if (expectedEx.isInstance(t)) return;
            recordFailure(new AssertionError(msg + " (wrong exception: " + t.getClass().getName() + ")", t));
            return;
        }
        recordFailure(new AssertionError(msg + " (expected " + expectedEx.getName() + ", but nothing thrown)"));
    }

    private static void recordFailure(Throwable t) {
        String loc = findCallerLocation(t);
        FAILURES.add(new Failure(currentSuite, currentSection, loc, t));
        System.err.println("     [FAIL] " + t.getClass().getSimpleName() + ": " + t.getMessage() + " at " + loc);
    }

    private static String findCallerLocation(Throwable t) {
        for (StackTraceElement el : t.getStackTrace()) {
            if (!el.getClassName().equals(TestHarness.class.getName())) {
                return el.getFileName() + ":" + el.getLineNumber();
            }
        }
        return "unknown";
    }

    @FunctionalInterface
    public interface ThrowingRunnable {
        void run() throws Exception;
    }
}