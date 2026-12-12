/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.core.arch.load;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public final class MouseLoadProgress {
    private static final Map<MouseLoadStage, Float> PROGRESS         = new ConcurrentHashMap<>();
    private static final Map<MouseLoadStage, Float> TOTALS           = new ConcurrentHashMap<>();
    private static final AtomicInteger              CORE_STEPS_DONE  = new AtomicInteger();
    private static final AtomicInteger              CORE_STEPS_TOTAL = new AtomicInteger();

    private static volatile String currentMod = "";

    static {
        for (MouseLoadStage s : MouseLoadStage.values()) {
            PROGRESS.put(s, 0f);
            TOTALS.put(s, 1f);
        }
    }

    private MouseLoadProgress() { }

    public static void setCoreSteps(int total) {
        CORE_STEPS_TOTAL.set(Math.max(1, total));
        CORE_STEPS_DONE.set(0);
        recalcCore();
    }

    public static void incrementCoreStep() {
        CORE_STEPS_DONE.incrementAndGet();
        recalcCore();
    }

    public static void setCoreStep(int done) {
        CORE_STEPS_DONE.set(Math.max(0, done));
        recalcCore();
    }

    private static void recalcCore() {
        int total = CORE_STEPS_TOTAL.get();
        int done  = Math.min(CORE_STEPS_DONE.get(), total);
        PROGRESS.put(MouseLoadStage.CORE, total > 0 ? (float) done / total : 0f);
    }

    public static void setCurrentMod(String modId) {
        currentMod = modId != null ? modId : "";
    }

    public static String getCurrentMod() {
        return currentMod;
    }

    public static void markModDone(String modId) {
        if (modId == null) return;
        if (modId.equals(currentMod)) currentMod = "";
    }

    public static void finishAllMods() {
        currentMod = "";
        PROGRESS.put(MouseLoadStage.MODS, 1f);
    }

    public static void set(MouseLoadStage stage, float value) {
        PROGRESS.put(stage, clamp(value));
    }

    public static float get(MouseLoadStage stage) {
        return PROGRESS.getOrDefault(stage, 0f);
    }

    private static float clamp(float v) {
        if (v < 0f) return 0f;
        return Math.min(v, 1f);
    }
}