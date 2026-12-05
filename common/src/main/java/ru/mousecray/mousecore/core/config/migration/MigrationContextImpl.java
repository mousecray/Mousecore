/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.core.config.migration;

import ru.mousecray.mousecore.api.anno.MethodReturnsNonnullByDefault;
import ru.mousecray.mousecore.api.config.migration.MigrationContext;

import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;

@MethodReturnsNonnullByDefault
@ParametersAreNonnullByDefault
public final class MigrationContextImpl implements MigrationContext {
    private final int                 fromVersion;
    private final int                 toVersion;
    private final Map<String, String> rawData;
    private final Map<String, String> renames = new LinkedHashMap<>();

    public MigrationContextImpl(int fromVersion, int toVersion, Map<String, String> rawData) {
        this.fromVersion = fromVersion;
        this.toVersion = toVersion;
        this.rawData = new LinkedHashMap<>(Objects.requireNonNull(rawData));
    }

    @Override public int getFromVersion()     { return fromVersion; }
    @Override public int getToVersion()       { return toVersion; }

    @Override public boolean has(String path) { return resolveExistingKey(path) != null; }

    @Nullable @Override
    public String getRaw(String path) {
        String key = resolveExistingKey(path);
        return key != null ? rawData.get(key) : null;
    }

    @Override
    public void rename(String oldPath, String newPath) {
        Objects.requireNonNull(oldPath);
        Objects.requireNonNull(newPath);
        String resolved = resolveExistingKey(oldPath);
        if (resolved != null) {
            String value = rawData.remove(resolved);
            rawData.put(newPath, value);
            renames.put(oldPath, newPath);
        }
    }

    @Override
    public void transform(String path, Function<String, String> transformer) {
        Objects.requireNonNull(path);
        Objects.requireNonNull(transformer);
        String resolved = resolveExistingKey(path);
        if (resolved != null) {
            String current     = rawData.get(resolved);
            String transformed = transformer.apply(current);
            if (transformed != null) rawData.put(resolved, transformed);
            else rawData.remove(resolved);
        }
    }

    @Override
    public void remove(String path) {
        Objects.requireNonNull(path);
        String resolved = resolveExistingKey(path);
        if (resolved != null) rawData.remove(resolved);
    }

    @Nullable
    private String resolveExistingKey(String path) {
        if (rawData.containsKey(path)) return path;
        String targetNorm = normalizePath(path);
        for (String existing : rawData.keySet()) if (normalizePath(existing).equals(targetNorm)) return existing;
        return null;
    }

    private static String normalizePath(String path) {
        return path.replace(" ", "").replace("_", "").toLowerCase(java.util.Locale.ROOT);
    }

    @Override
    public void putRaw(String path, String rawValue) {
        Objects.requireNonNull(path);
        Objects.requireNonNull(rawValue);
        rawData.put(path, rawValue);
    }

    @Override public Map<String, String> getRawData() { return rawData; }
    public Map<String, String> getRenames()           { return renames; }
}