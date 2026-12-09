package ru.mousecray.mousecore.config;

import ru.mousecray.mousecore.core.config.io.ConfigIOThread;
import ru.mousecray.mousecore.data.MouseDataTest;

import static ru.mousecray.mousecore.TestHarness.*;

public final class RunAllConfigTests {
    public static void main(String[] args) {
        int exitCode;
        try {
            resetCounters();
            cleanDir(TEST_DIR);
            ensureBootstrap();

            beginSuite("[1/4] AllTypesAndContainersTest");
            try {
                AllTypesAndContainersTest.run();
            } catch (Throwable t) {
                t.printStackTrace(System.err);
            }

            beginSuite("[2/4] GroupsConstraintsSidesTest");
            try {
                GroupsConstraintsSidesTest.run();
            } catch (Throwable t) {
                t.printStackTrace(System.err);
            }

            beginSuite("[3/4] MigrationAndParserResilienceTest");
            try {
                MigrationAndParserResilienceTest.run();
            } catch (Throwable t) {
                t.printStackTrace(System.err);
            }

            beginSuite("[4/4] MouseDataTest");
            try {
                MouseDataTest.run();
            } catch (Throwable t) {
                t.printStackTrace(System.err);
            }

            exitCode = printReportAndGetExitCode();
        } finally {
            ConfigIOThread.getInstance().stopWork();
        }
        System.exit(exitCode);
    }
}