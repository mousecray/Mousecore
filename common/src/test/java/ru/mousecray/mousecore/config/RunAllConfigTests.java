package ru.mousecray.mousecore.config;

import ru.mousecray.mousecore.core.config.io.ConfigIOThread;

import static ru.mousecray.mousecore.config.TestHarness.*;

public final class RunAllConfigTests {
    public static void main(String[] args) {
        int exitCode;
        try {
            resetCounters();
            cleanDir(TEST_DIR);

            beginSuite("[1/3] AllTypesAndContainersTest");
            try {
                AllTypesAndContainersTest.run();
            } catch (Throwable t) {
                t.printStackTrace(System.err);
            }

            beginSuite("[2/3] GroupsConstraintsSidesTest");
            try {
                GroupsConstraintsSidesTest.run();
            } catch (Throwable t) {
                t.printStackTrace(System.err);
            }

            beginSuite("[3/3] MigrationAndParserResilienceTest");
            try {
                MigrationAndParserResilienceTest.run();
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