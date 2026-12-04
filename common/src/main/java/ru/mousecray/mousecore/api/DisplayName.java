/*******************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 ******************************************************************************/

package ru.mousecray.mousecore.api;

import com.google.common.collect.ImmutableMap;
import ru.mousecray.mousecore.api.config.utils.ConfigLang;
import ru.mousecray.mousecore.api.utils.MouseCollections;
import ru.mousecray.mousecore.api.utils.MouseStrings;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

public final class DisplayName {
    @Nonnull private final String                           internalName;
    @Nonnull private final String                           displayName;
    @Nonnull private final String                           defaultDisplayName;
    @Nonnull private final ImmutableMap<ConfigLang, String> localizedNames;

    public DisplayName(@Nonnull String internalName, @Nonnull String displayName) {
        this(internalName, displayName, ImmutableMap.of());
    }

    @SuppressWarnings("DataFlowIssue")
    public DisplayName(@Nonnull String internalName, @Nonnull String displayName, @Nullable Map<ConfigLang, String> localizedNames) {
        Objects.requireNonNull(internalName);
        Objects.requireNonNull(displayName);
        internalName = MouseStrings.trimWith(internalName, true, '\t');
        displayName = MouseStrings.trimWith(displayName, true, '\t');
        if (internalName.isEmpty()) throw new IllegalArgumentException("internalName cannot be empty");
        if (displayName.isEmpty()) throw new IllegalArgumentException("displayName cannot be empty");
        if (internalName.contains(".") || internalName.contains(" ") || internalName.contains("\t")) {
            throw new IllegalArgumentException("internalName cannot contains spaces, tabs or points");
        }
        if (displayName.contains("\t")) throw new IllegalArgumentException("displayName cannot contains tabs");

        this.internalName = internalName;
        this.displayName = displayName;
        defaultDisplayName = displayName;

        if (localizedNames == null || localizedNames.isEmpty()) {
            this.localizedNames = ImmutableMap.of();
        } else {
            Map<ConfigLang, String> map = MouseCollections.mapEnum((k, v) -> {
                if (v == null) return null;
                String trimmed = MouseStrings.trimWith(v, true, '\t');
                return (trimmed == null || trimmed.isEmpty() || trimmed.contains("\t")) ? null : trimmed;
            }, true, localizedNames, ConfigLang.class);
            this.localizedNames = map.isEmpty() ? ImmutableMap.of() : ImmutableMap.copyOf(map);
        }
    }

    private DisplayName(
            @Nonnull String internalName,
            @Nonnull String displayName,
            @Nonnull String defaultDisplayName,
            @Nonnull ImmutableMap<ConfigLang, String> localizedNames
    ) {
        this.internalName = internalName;
        this.displayName = displayName;
        this.defaultDisplayName = defaultDisplayName;
        this.localizedNames = localizedNames;
    }

    @Nonnull public String getInternalName()       { return internalName; }
    @Nonnull public String getDisplayName()        { return displayName; }
    @Nonnull public String getDefaultDisplayName() { return defaultDisplayName; }

    @Nonnull
    public String getDisplayName(@Nonnull ConfigLang active, @Nonnull ConfigLang fallback) {
        String s = localizedNames.get(active);
        if (s != null) return s;
        s = localizedNames.get(fallback);
        return s != null ? s : defaultDisplayName;
    }

    @Nonnull
    public String getDisplayName(@Nonnull ConfigLang active) {
        return getDisplayName(active, ConfigLang.EN_US);
    }

    public boolean matchesDisplayName(@Nullable String inputName) {
        if (inputName == null) return false;
        if (displayName.equalsIgnoreCase(inputName) || defaultDisplayName.equalsIgnoreCase(inputName)) return true;
        for (String loc : localizedNames.values()) if (loc.equalsIgnoreCase(inputName)) return true;
        return false;
    }

    public boolean matches(@Nullable String inputName) {
        if (inputName == null) return false;
        return internalName.equalsIgnoreCase(inputName) || matchesDisplayName(inputName);
    }

    public DisplayName withLocalizations(@Nullable Map<ConfigLang, String> translations) {
        if (translations == null || translations.isEmpty()) return this;
        Map<ConfigLang, String> merged = new EnumMap<>(ConfigLang.class);
        merged.putAll(localizedNames);
        merged.putAll(translations);
        return new DisplayName(internalName, displayName, merged);
    }

    public DisplayName forLanguage(@Nonnull ConfigLang active, @Nonnull ConfigLang fallback) {
        String resolved = getDisplayName(active, fallback);
        if (resolved.equals(displayName)) return this;
        return new DisplayName(internalName, resolved, defaultDisplayName, localizedNames);
    }

    @Override @Nonnull
    public String toString() { return "DisplayName{internalName='" + internalName + '\'' + ", displayName='" + displayName + '\'' + '}'; }
    @Override public int hashCode() { return Objects.hash(internalName, displayName); }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DisplayName that = (DisplayName) o;
        return internalName.equals(that.internalName) && displayName.equals(that.displayName);
    }
}