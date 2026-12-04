/*******************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 ******************************************************************************/

package ru.mousecray.mousecore.core.config.utils;

import com.google.common.collect.ImmutableList;
import org.apache.commons.lang3.tuple.Pair;
import org.apache.commons.lang3.tuple.Triple;
import ru.mousecray.mousecore.api.DisplayName;
import ru.mousecray.mousecore.api.anno.MethodReturnsNonnullByDefault;
import ru.mousecray.mousecore.api.config.utils.ConfigDictionary;
import ru.mousecray.mousecore.api.config.utils.ConfigLang;
import ru.mousecray.mousecore.api.config.val.ILocaleType;
import ru.mousecray.mousecore.api.customtype.type.IValType;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import java.util.*;

@MethodReturnsNonnullByDefault
@ParametersAreNonnullByDefault
public class ConfigDictionaryImpl implements ConfigDictionary {
    @Nonnull private volatile ConfigLang activeLanguage;
    @Nonnull private final    ConfigLang fallbackLanguage;
    @Nullable private final   ConfigLang fixedLanguage;

    private final Map<ConfigLang, Map<ILocaleType, String>>                            localeTypes;
    private final Map<ConfigLang, Map<IValType, List<Pair<String, String>>>>           defThreshold;
    private final Map<ConfigLang, Map<IValType, List<String>>>                         defUseList;
    private final Map<ConfigLang, Map<IValType, List<Triple<String, String, String>>>> defStandard;
    private final Map<ConfigLang, Map<IValType, String>>                               localizedValTypes;
    private final Map<ConfigLang, Map<IValType, String>>                               rulesValTypes;

    public ConfigDictionaryImpl(ConfigLang lang) {
        this(lang, lang, null,
                new EnumMap<>(ConfigLang.class), new EnumMap<>(ConfigLang.class),
                new EnumMap<>(ConfigLang.class), new EnumMap<>(ConfigLang.class),
                new EnumMap<>(ConfigLang.class), new EnumMap<>(ConfigLang.class));
    }

    public ConfigDictionaryImpl(ConfigLang lang, boolean fixedLanguage) {
        this(lang, lang, fixedLanguage ? lang : null,
                new EnumMap<>(ConfigLang.class), new EnumMap<>(ConfigLang.class),
                new EnumMap<>(ConfigLang.class), new EnumMap<>(ConfigLang.class),
                new EnumMap<>(ConfigLang.class), new EnumMap<>(ConfigLang.class));
    }

    public ConfigDictionaryImpl(
            ConfigLang activeLanguage,
            ConfigLang fallbackLanguage,
            @Nullable ConfigLang fixedLanguage,
            Map<ConfigLang, Map<ILocaleType, String>> localeTypes,
            Map<ConfigLang, Map<IValType, List<Pair<String, String>>>> defThreshold,
            Map<ConfigLang, Map<IValType, List<String>>> defUseList,
            Map<ConfigLang, Map<IValType, List<Triple<String, String, String>>>> defStandard,
            Map<ConfigLang, Map<IValType, String>> localizedValTypes,
            Map<ConfigLang, Map<IValType, String>> rulesValTypes
    ) {
        this.activeLanguage = Objects.requireNonNull(activeLanguage);
        this.fallbackLanguage = Objects.requireNonNull(fallbackLanguage);
        this.fixedLanguage = fixedLanguage;
        this.localeTypes = localeTypes;
        this.defThreshold = defThreshold;
        this.defUseList = defUseList;
        this.defStandard = defStandard;
        this.localizedValTypes = localizedValTypes;
        this.rulesValTypes = rulesValTypes;
    }

    @Override public ConfigLang getActiveLanguage()   { return activeLanguage; }
    public void setActiveLanguage(ConfigLang lang)    { activeLanguage = Objects.requireNonNull(lang); }
    @Override public ConfigLang getFallbackLanguage() { return fallbackLanguage; }

    @Nullable
    private <K, V> V lookup(Map<ConfigLang, Map<K, V>> table, K key) {
        Map<K, V> activeMap = table.get(activeLanguage);
        if (activeMap != null) {
            V val = activeMap.get(key);
            if (val != null) return val;
        }

        Map<K, V> fallbackMap = table.get(fallbackLanguage);
        if (fallbackMap != null) {
            V val = fallbackMap.get(key);
            if (val != null) return val;
        }

        if (fallbackLanguage != ConfigLang.EN_US) {
            Map<K, V> enMap = table.get(ConfigLang.EN_US);
            if (enMap != null) return enMap.get(key);
        }

        return null;
    }

    @Override
    public String getLocaleForType(IValType type) {
        Objects.requireNonNull(type);
        String result = lookup(localizedValTypes, type);
        return result != null ? result : type.getDisplayName();
    }

    @Nullable @Override
    public String getRulesForType(IValType type) {
        Objects.requireNonNull(type);
        return lookup(rulesValTypes, type);
    }

    @Nullable @Override
    public ImmutableList<Pair<String, String>> getDefThresholdForType(IValType type) {
        Objects.requireNonNull(type);
        List<Pair<String, String>> list = lookup(defThreshold, type);
        return list != null ? ImmutableList.copyOf(list) : null;
    }

    @Nullable @Override
    public ImmutableList<String> getDefUseListForType(IValType type) {
        Objects.requireNonNull(type);
        List<String> list = lookup(defUseList, type);
        return list != null ? ImmutableList.copyOf(list) : null;
    }

    @Nullable @Override
    public ImmutableList<Triple<String, String, String>> getDefStandardForType(IValType type) {
        Objects.requireNonNull(type);
        List<Triple<String, String, String>> list = lookup(defStandard, type);
        return list != null ? ImmutableList.copyOf(list) : null;
    }

    @Override
    public List<Pair<DisplayName, DisplayName>> getLocalizedDefThresholdForType(IValType type) {
        Objects.requireNonNull(type);
        int maxCount = 0;
        for (Map<IValType, List<Pair<String, String>>> langMap : defThreshold.values()) {
            List<Pair<String, String>> list = langMap.get(type);
            if (list != null && list.size() > maxCount) maxCount = list.size();
        }
        if (maxCount == 0) return Collections.emptyList();

        List<Pair<DisplayName, DisplayName>> result = new ArrayList<>(maxCount);
        for (int i = 0; i < maxCount; i++) {
            Map<ConfigLang, String> maxMap = new EnumMap<>(ConfigLang.class);
            Map<ConfigLang, String> minMap = new EnumMap<>(ConfigLang.class);
            for (Map.Entry<ConfigLang, Map<IValType, List<Pair<String, String>>>> entry : defThreshold.entrySet()) {
                List<Pair<String, String>> list = entry.getValue().get(type);
                if (list != null && i < list.size()) {
                    Pair<String, String> pair = list.get(i);
                    maxMap.put(entry.getKey(), pair.getLeft());
                    minMap.put(entry.getKey(), pair.getRight());
                }
            }
            String      initialMax = maxMap.getOrDefault(activeLanguage, maxMap.getOrDefault(fallbackLanguage, "threshold_max_" + i));
            String      initialMin = minMap.getOrDefault(activeLanguage, minMap.getOrDefault(fallbackLanguage, "threshold_min_" + i));
            DisplayName maxName    = new DisplayName("internal$threshold_max_" + i, initialMax, maxMap).forLanguage(activeLanguage, fallbackLanguage);
            DisplayName minName    = new DisplayName("internal$threshold_min_" + i, initialMin, minMap).forLanguage(activeLanguage, fallbackLanguage);
            result.add(Pair.of(maxName, minName));
        }
        return Collections.unmodifiableList(result);
    }

    @Override
    public List<Triple<DisplayName, DisplayName, DisplayName>> getLocalizedDefStandardForType(IValType type) {
        Objects.requireNonNull(type);
        int maxCount = 0;
        for (Map<IValType, List<Triple<String, String, String>>> langMap : defStandard.values()) {
            List<Triple<String, String, String>> list = langMap.get(type);
            if (list != null && list.size() > maxCount) maxCount = list.size();
        }
        if (maxCount == 0) return Collections.emptyList();

        List<Triple<DisplayName, DisplayName, DisplayName>> result = new ArrayList<>(maxCount);
        for (int i = 0; i < maxCount; i++) {
            Map<ConfigLang, String> lowMap  = new EnumMap<>(ConfigLang.class);
            Map<ConfigLang, String> midMap  = new EnumMap<>(ConfigLang.class);
            Map<ConfigLang, String> highMap = new EnumMap<>(ConfigLang.class);
            for (Map.Entry<ConfigLang, Map<IValType, List<Triple<String, String, String>>>> entry : defStandard.entrySet()) {
                List<Triple<String, String, String>> list = entry.getValue().get(type);
                if (list != null && i < list.size()) {
                    Triple<String, String, String> triple = list.get(i);
                    lowMap.put(entry.getKey(), triple.getLeft());
                    midMap.put(entry.getKey(), triple.getMiddle());
                    highMap.put(entry.getKey(), triple.getRight());
                }
            }
            String initialLow  = lowMap.getOrDefault(activeLanguage, lowMap.getOrDefault(fallbackLanguage, "standard_low_" + i));
            String initialMid  = midMap.getOrDefault(activeLanguage, midMap.getOrDefault(fallbackLanguage, "standard_mid_" + i));
            String initialHigh = highMap.getOrDefault(activeLanguage, highMap.getOrDefault(fallbackLanguage, "standard_high_" + i));

            DisplayName lowName  = new DisplayName("internal$standard_low_" + i, initialLow, lowMap).forLanguage(activeLanguage, fallbackLanguage);
            DisplayName midName  = new DisplayName("internal$standard_mid_" + i, initialMid, midMap).forLanguage(activeLanguage, fallbackLanguage);
            DisplayName highName = new DisplayName("internal$standard_high_" + i, initialHigh, highMap).forLanguage(activeLanguage, fallbackLanguage);
            result.add(Triple.of(lowName, midName, highName));
        }
        return Collections.unmodifiableList(result);
    }

    @Override
    public List<DisplayName> getLocalizedDefUseListForType(IValType type) {
        Objects.requireNonNull(type);
        int maxCount = 0;
        for (Map<IValType, List<String>> langMap : defUseList.values()) {
            List<String> list = langMap.get(type);
            if (list != null && list.size() > maxCount) maxCount = list.size();
        }
        if (maxCount == 0) return Collections.emptyList();

        List<DisplayName> result = new ArrayList<>(maxCount);
        for (int i = 0; i < maxCount; i++) {
            Map<ConfigLang, String> map = new EnumMap<>(ConfigLang.class);
            for (Map.Entry<ConfigLang, Map<IValType, List<String>>> entry : defUseList.entrySet()) {
                List<String> list = entry.getValue().get(type);
                if (list != null && i < list.size()) {
                    map.put(entry.getKey(), list.get(i));
                }
            }
            String initial = map.getOrDefault(activeLanguage, map.getOrDefault(fallbackLanguage, "use_list_" + i));
            result.add(new DisplayName("internal$use_list_" + i, initial, map).forLanguage(activeLanguage, fallbackLanguage));
        }
        return Collections.unmodifiableList(result);
    }

    @Override
    public String getLocaleForLocale(ILocaleType type) {
        Objects.requireNonNull(type);
        String result = lookup(localeTypes, type);
        return result != null ? result : type.getDisplayName();
    }

    @Override public boolean isDynamicLanguage() { return fixedLanguage == null; }

    @Override
    public Map<ConfigLang, String> getAllLocalesForLocale(ILocaleType type) {
        Objects.requireNonNull(type);
        Map<ConfigLang, String> result = new EnumMap<>(ConfigLang.class);
        for (Map.Entry<ConfigLang, Map<ILocaleType, String>> entry : localeTypes.entrySet()) {
            String val = entry.getValue().get(type);
            if (val != null) result.put(entry.getKey(), val);
        }
        return result.isEmpty() ? Collections.emptyMap() : Collections.unmodifiableMap(result);
    }
}