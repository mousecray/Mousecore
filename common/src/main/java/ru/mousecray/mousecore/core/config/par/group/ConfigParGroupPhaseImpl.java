/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.core.config.par.group;

import org.apache.commons.lang3.tuple.Pair;
import ru.mousecray.mousecore.api.DisplayName;
import ru.mousecray.mousecore.api.anno.FieldsAreNonnullByDefault;
import ru.mousecray.mousecore.api.anno.MethodReturnsNonnullByDefault;
import ru.mousecray.mousecore.api.config.par.group.ConfigParGroupPhase;
import ru.mousecray.mousecore.api.config.utils.ConfigDictionary;
import ru.mousecray.mousecore.api.config.utils.ConfigLang;
import ru.mousecray.mousecore.api.config.utils.ConfigLocaleType;
import ru.mousecray.mousecore.api.customtype.CustomType;
import ru.mousecray.mousecore.api.customtype.NumberType;
import ru.mousecray.mousecore.core.config.par.ConfigParDisablerImpl;
import ru.mousecray.mousecore.core.config.val.ConfigValImpl;
import ru.mousecray.mousecore.core.config.val.number.ConfigValRangeImpl;

import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import java.util.*;
import java.util.concurrent.atomic.AtomicReferenceFieldUpdater;

@FieldsAreNonnullByDefault
@MethodReturnsNonnullByDefault
@ParametersAreNonnullByDefault
public class ConfigParGroupPhaseImpl<VAL extends CustomType<?>>
        extends ConfigParGroupImpl<VAL> implements ConfigParGroupPhase<VAL> {

    @SuppressWarnings("rawtypes")
    private static final AtomicReferenceFieldUpdater<ConfigParGroupPhaseImpl, DisplayName> FALLBACK_NAME_UPDATER =
            AtomicReferenceFieldUpdater.newUpdater(ConfigParGroupPhaseImpl.class, DisplayName.class, "fallbackParName");

    @FunctionalInterface
    public interface KeyUpdater {
        DisplayName update(DisplayName target, ConfigLang active, ConfigLang fallback);
    }

    public static final class PhaseSlot<V extends CustomType<?>> {
        @SuppressWarnings("rawtypes")
        private static final AtomicReferenceFieldUpdater<PhaseSlot, DisplayName> BASE_NAME_UPDATER =
                AtomicReferenceFieldUpdater.newUpdater(PhaseSlot.class, DisplayName.class, "baseName");
        @SuppressWarnings("rawtypes")
        private static final AtomicReferenceFieldUpdater<PhaseSlot, DisplayName> VAL_NAME_UPDATER  =
                AtomicReferenceFieldUpdater.newUpdater(PhaseSlot.class, DisplayName.class, "valueName");
        @SuppressWarnings("rawtypes")
        private static final AtomicReferenceFieldUpdater<PhaseSlot, DisplayName> RNG_NAME_UPDATER  =
                AtomicReferenceFieldUpdater.newUpdater(PhaseSlot.class, DisplayName.class, "rangeName");

        private volatile DisplayName        baseName;
        private volatile DisplayName        valueName;
        private volatile DisplayName        rangeName;
        private final    ConfigValImpl<V>   valueVal;
        private final    ConfigValRangeImpl rangeVal;

        public PhaseSlot(
                DisplayName baseName,
                DisplayName valueName,
                DisplayName rangeName,
                ConfigValImpl<V> valueVal,
                ConfigValRangeImpl rangeVal
        ) {
            this.baseName = Objects.requireNonNull(baseName);
            this.valueName = Objects.requireNonNull(valueName);
            this.rangeName = Objects.requireNonNull(rangeName);
            this.valueVal = Objects.requireNonNull(valueVal);
            this.rangeVal = Objects.requireNonNull(rangeVal);
        }

        public DisplayName baseName()        { return baseName; }
        public DisplayName valueName()       { return valueName; }
        public DisplayName rangeName()       { return rangeName; }
        public ConfigValImpl<V> valueVal()   { return valueVal; }
        public ConfigValRangeImpl rangeVal() { return rangeVal; }

        public void updateBaseLocalizations(Map<ConfigLang, String> translations) {
            BASE_NAME_UPDATER.updateAndGet(this, cur -> cur.withLocalizations(translations));
        }

        public void refreshWithDictionary(
                ConfigLang active, ConfigLang fallback,
                String defValWord, String defRngWord,
                Map<ConfigLang, String> valLocales, Map<ConfigLang, String> rngLocales,
                KeyUpdater keyUpdater
        ) {
            DisplayName base = baseName;

            Map<ConfigLang, String> combinedValMap = new EnumMap<>(ConfigLang.class);
            Map<ConfigLang, String> combinedRngMap = new EnumMap<>(ConfigLang.class);
            for (ConfigLang lang : ConfigLang.values()) {
                String pName   = base.getDisplayName(lang, fallback);
                String vSuffix = valLocales.getOrDefault(lang, defValWord);
                String rSuffix = rngLocales.getOrDefault(lang, defRngWord);
                combinedValMap.put(lang, pName + " (" + vSuffix + ")");
                combinedRngMap.put(lang, pName + " (" + rSuffix + ")");
            }

            String baseDef = base.getDisplayName(active, fallback);
            VAL_NAME_UPDATER.updateAndGet(this, cur -> keyUpdater.update(
                    new DisplayName(cur.getInternalName(), baseDef + " (" + defValWord + ")", combinedValMap),
                    active, fallback
            ));
            RNG_NAME_UPDATER.updateAndGet(this, cur -> keyUpdater.update(
                    new DisplayName(cur.getInternalName(), baseDef + " (" + defRngWord + ")", combinedRngMap),
                    active, fallback
            ));
        }
    }

    protected volatile      DisplayName          fallbackParName;
    @Nullable private final ConfigLocaleType     fallbackLocaleType;
    private final           List<PhaseSlot<VAL>> phaseSlots;

    public ConfigParGroupPhaseImpl(
            DisplayName name,
            @Nullable ConfigParDisablerImpl disablePar,
            Pair<DisplayName, ? extends ConfigValImpl<VAL>> fallbackVal,
            @Nullable ConfigLocaleType fallbackLocaleType,
            @Nullable String comment,
            List<PhaseSlot<VAL>> slots
    ) {
        super(name, disablePar, fallbackVal, comment, buildPhaseMap(slots));
        fallbackParName = fallbackVal.getKey();
        this.fallbackLocaleType = fallbackLocaleType;
        phaseSlots = List.copyOf(slots);
    }

    private static <V extends CustomType<?>> Map<DisplayName, ConfigValImpl<? extends CustomType<?>>> buildPhaseMap(List<PhaseSlot<V>> slots) {
        Map<DisplayName, ConfigValImpl<? extends CustomType<?>>> map = new LinkedHashMap<>();
        for (PhaseSlot<V> slot : slots) {
            map.put(slot.valueName(), slot.valueVal());
            map.put(slot.rangeName(), slot.rangeVal());
        }
        return map;
    }

    public void updateFallbackLocalizations(Map<ConfigLang, String> translations) {
        FALLBACK_NAME_UPDATER.updateAndGet(this, cur -> applyCustomLocalizations(cur, translations));
    }

    public void updatePhaseBaseLocalizations(int slotIndex, Map<ConfigLang, String> translations) {
        if (slotIndex >= 0 && slotIndex < phaseSlots.size()) {
            PhaseSlot<VAL> slot = phaseSlots.get(slotIndex);
            slot.updateBaseLocalizations(translations);
            if (config != null) {
                ConfigDictionary dict     = config.getDictionary();
                ConfigLang       active   = dict.getActiveLanguage();
                ConfigLang       fallback = dict.getFallbackLanguage();
                slot.refreshWithDictionary(
                        active, fallback,
                        dict.getLocaleForLocale(ConfigLocaleType.GROUP_VALUE),
                        dict.getLocaleForLocale(ConfigLocaleType.GROUP_RANGE),
                        dict.getAllLocalesForLocale(ConfigLocaleType.GROUP_VALUE),
                        dict.getAllLocalesForLocale(ConfigLocaleType.GROUP_RANGE),
                        this::updateValueKey
                );
            }
        }
    }

    @Override
    protected void refreshActiveDisplayName() {
        super.refreshActiveDisplayName();
        if (config != null) {
            ConfigDictionary dict     = config.getDictionary();
            ConfigLang       active   = dict.getActiveLanguage();
            ConfigLang       fallback = dict.getFallbackLanguage();

            FALLBACK_NAME_UPDATER.updateAndGet(this, cur -> resolveDynamicSlot(cur, fallbackLocaleType, dict, active, fallback));

            String                  defValWord = dict.getLocaleForLocale(ConfigLocaleType.GROUP_VALUE);
            String                  defRngWord = dict.getLocaleForLocale(ConfigLocaleType.GROUP_RANGE);
            Map<ConfigLang, String> valLocales = dict.getAllLocalesForLocale(ConfigLocaleType.GROUP_VALUE);
            Map<ConfigLang, String> rngLocales = dict.getAllLocalesForLocale(ConfigLocaleType.GROUP_RANGE);

            for (PhaseSlot<VAL> slot : phaseSlots) {
                slot.refreshWithDictionary(active, fallback, defValWord, defRngWord, valLocales, rngLocales, this::updateValueKey);
            }
        }
    }

    @Override
    public VAL select(double number) {
        return readLocked(() -> {
            if (isDisabled()) return getFallbackValue();
            for (PhaseSlot<VAL> slot : phaseSlots) if (slot.rangeVal().contains(number)) return slot.valueVal().getValue();
            return getFallbackValue();
        });
    }

    @Override
    public VAL select(@Nullable NumberType<?> number) {
        return number != null ? select(number.asDouble()) : getFallbackValue();
    }

    @Override public VAL getMainValue()     { return getFallbackValue(); }
    @Override public VAL getFallbackValue() { return getConfigVal().getValue(); }
}