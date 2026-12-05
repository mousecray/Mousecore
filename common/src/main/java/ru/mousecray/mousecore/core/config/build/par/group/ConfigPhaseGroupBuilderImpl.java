/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.core.config.build.par.group;

import org.apache.commons.lang3.tuple.Pair;
import ru.mousecray.mousecore.api.DisplayName;
import ru.mousecray.mousecore.api.anno.MethodReturnsNonnullByDefault;
import ru.mousecray.mousecore.api.config.build.par.group.ConfigPhaseGroupBuilder;
import ru.mousecray.mousecore.api.config.utils.ConfigDictionary;
import ru.mousecray.mousecore.api.config.utils.ConfigLang;
import ru.mousecray.mousecore.api.config.utils.ConfigLocaleType;
import ru.mousecray.mousecore.api.config.val.ConfigVal;
import ru.mousecray.mousecore.api.customtype.CustomType;
import ru.mousecray.mousecore.api.customtype.values.number.RangeType;
import ru.mousecray.mousecore.core.config.build.MouseConfigBuilderImpl;
import ru.mousecray.mousecore.core.config.par.group.ConfigParGroupPhaseImpl;
import ru.mousecray.mousecore.core.config.val.ConfigValImpl;
import ru.mousecray.mousecore.core.config.val.number.ConfigValRangeImpl;

import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import java.util.*;

@MethodReturnsNonnullByDefault
@ParametersAreNonnullByDefault
public final class ConfigPhaseGroupBuilderImpl<VAL extends CustomType<?>> implements ConfigPhaseGroupBuilder<VAL> {
    private final     ConfigParameterGroupBuilderImpl<VAL>         parentGroupBuilder;
    private           Pair<DisplayName, ConfigValImpl<VAL>>        fallbackPar;
    @Nullable private ConfigLocaleType                             fallbackLocaleType;
    private final     List<ConfigParGroupPhaseImpl.PhaseSlot<VAL>> slots        = new ArrayList<>();
    private           int                                          phaseCounter = 1;

    @Nullable private ConfigParGroupPhaseImpl<VAL> builtGroup;

    public ConfigPhaseGroupBuilderImpl(ConfigParameterGroupBuilderImpl<VAL> parentGroupBuilder) {
        this.parentGroupBuilder = Objects.requireNonNull(parentGroupBuilder);
    }

    @Override public ConfigPhaseGroupBuilderImpl<VAL> setFallback(DisplayName name, ConfigVal<VAL> fallbackVal) {
        fallbackPar = Pair.of(Objects.requireNonNull(name), (ConfigValImpl<VAL>) Objects.requireNonNull(fallbackVal));
        fallbackLocaleType = null;
        return this;
    }

    @Override public ConfigPhaseGroupBuilderImpl<VAL> setFallback(String displayName, ConfigVal<VAL> fallbackVal) {
        return setFallback(new DisplayName("internal$fallback", displayName), fallbackVal);
    }

    @Override public ConfigPhaseGroupBuilderImpl<VAL> setFallbackKey(String translationKey, ConfigVal<VAL> fallbackVal) {
        DisplayName name = new DisplayName("internal$fallback", translationKey);
        setFallback(name, fallbackVal);
        parentGroupBuilder.configBuilder.requestTranslation(translationKey, trans -> {
            if (!trans.isEmpty()) {
                if (fallbackPar != null) fallbackPar = Pair.of(fallbackPar.getKey().withLocalizations(trans), fallbackPar.getValue());
                if (builtGroup != null) builtGroup.updateFallbackLocalizations(trans);
            }
        });
        return this;
    }

    @SuppressWarnings("DataFlowIssue") @Override public ConfigPhaseGroupBuilderImpl<VAL> setFallback(ConfigVal<VAL> fallbackVal) {
        Map<ConfigLang, String> allLocales = hasDictionary()
                ? getDictionary().getAllLocalesForLocale(ConfigLocaleType.GROUP_FALLBACK)
                : Collections.emptyMap();
        String def = hasDictionary() ? getDictionary().getLocaleForLocale(ConfigLocaleType.GROUP_FALLBACK) : ConfigLocaleType.GROUP_FALLBACK.getDisplayName();
        setFallback(new DisplayName("internal$fallback", def, allLocales), fallbackVal);
        fallbackLocaleType = ConfigLocaleType.GROUP_FALLBACK;
        return this;
    }

    @SuppressWarnings("DataFlowIssue") @Override public ConfigPhaseGroupBuilderImpl<VAL> addPhase(
            DisplayName phaseName,
            ConfigVal<VAL> phaseValue,
            double minRange,
            double maxRange
    ) {
        Objects.requireNonNull(phaseName);
        Objects.requireNonNull(phaseValue);

        String valWord = resolveLocale(ConfigLocaleType.GROUP_VALUE);
        String rngWord = resolveLocale(ConfigLocaleType.GROUP_RANGE);

        Map<ConfigLang, String> valLocales = hasDictionary() ? getDictionary().getAllLocalesForLocale(ConfigLocaleType.GROUP_VALUE) : Collections.emptyMap();
        Map<ConfigLang, String> rngLocales = hasDictionary() ? getDictionary().getAllLocalesForLocale(ConfigLocaleType.GROUP_RANGE) : Collections.emptyMap();

        Map<ConfigLang, String> combinedValMap = new EnumMap<>(ConfigLang.class);
        Map<ConfigLang, String> combinedRngMap = new EnumMap<>(ConfigLang.class);
        for (ConfigLang lang : ConfigLang.values()) {
            String pName   = phaseName.getDisplayName(lang, ConfigLang.EN_US);
            String vSuffix = valLocales.getOrDefault(lang, ConfigLocaleType.GROUP_VALUE.getDisplayName());
            String rSuffix = rngLocales.getOrDefault(lang, ConfigLocaleType.GROUP_RANGE.getDisplayName());
            combinedValMap.put(lang, pName + " (" + vSuffix + ")");
            combinedRngMap.put(lang, pName + " (" + rSuffix + ")");
        }

        DisplayName vName = new DisplayName(
                "internal$phase_val$" + phaseCounter,
                phaseName.getDisplayName() + " (" + valWord + ")",
                combinedValMap
        );
        DisplayName rName = new DisplayName(
                "internal$phase_rng$" + phaseCounter,
                phaseName.getDisplayName() + " (" + rngWord + ")",
                combinedRngMap
        );
        phaseCounter++;

        RangeType rangeDef = RangeType.create(minRange, maxRange);
        ConfigValRangeImpl rangeVal = new ConfigValRangeImpl(
                rangeDef, rangeDef, null, null, false, false, null, null, null
        );

        slots.add(new ConfigParGroupPhaseImpl.PhaseSlot<>(
                phaseName, vName, rName, (ConfigValImpl<VAL>) phaseValue, rangeVal
        ));
        return this;
    }

    @Override public ConfigPhaseGroupBuilderImpl<VAL> addPhase(
            String phaseName,
            ConfigVal<VAL> phaseValue,
            double minRange,
            double maxRange
    ) {
        return addPhase(new DisplayName("internal$raw_phase_" + phaseCounter, phaseName), phaseValue, minRange, maxRange);
    }

    @SuppressWarnings("DataFlowIssue") @Override public ConfigPhaseGroupBuilderImpl<VAL> addPhaseKey(
            String phaseNameKey,
            ConfigVal<VAL> phaseValue,
            double minRange,
            double maxRange
    ) {
        DisplayName rawName          = new DisplayName("internal$raw_phase_" + phaseCounter, phaseNameKey);
        int         currentSlotIndex = slots.size();

        addPhase(rawName, phaseValue, minRange, maxRange);

        parentGroupBuilder.configBuilder.requestTranslation(phaseNameKey, trans -> {
            if (!trans.isEmpty()) {
                if (builtGroup != null) {
                    builtGroup.updatePhaseBaseLocalizations(currentSlotIndex, trans);
                } else if (currentSlotIndex < slots.size()) {
                    ConfigParGroupPhaseImpl.PhaseSlot<VAL> slot = slots.get(currentSlotIndex);
                    slot.updateBaseLocalizations(trans);
                    if (hasDictionary()) {
                        ConfigDictionary dict = getDictionary();
                        slot.refreshWithDictionary(
                                dict.getActiveLanguage(), dict.getFallbackLanguage(),
                                dict.getLocaleForLocale(ConfigLocaleType.GROUP_VALUE),
                                dict.getLocaleForLocale(ConfigLocaleType.GROUP_RANGE),
                                dict.getAllLocalesForLocale(ConfigLocaleType.GROUP_VALUE),
                                dict.getAllLocalesForLocale(ConfigLocaleType.GROUP_RANGE),
                                DisplayName::forLanguage
                        );
                    }
                }
            }
        });

        return this;
    }

    @SuppressWarnings("DataFlowIssue")
    private String resolveLocale(ConfigLocaleType localeType) {
        return hasDictionary() ? getDictionary().getLocaleForLocale(localeType) : localeType.getDisplayName();
    }

    @Override public ConfigParameterGroupBuilderImpl<VAL> buildPhaseGroup() {
        if (fallbackPar == null) throw new IllegalStateException("Phase group requires fallback value");
        if (slots.isEmpty()) throw new IllegalStateException("Phase group requires at least one phase slot");

        ConfigParGroupPhaseImpl<VAL> group = new ConfigParGroupPhaseImpl<>(
                parentGroupBuilder.name, parentGroupBuilder.getDisabler(),
                fallbackPar, fallbackLocaleType,
                parentGroupBuilder.getComment(), slots
        );
        builtGroup = group;
        parentGroupBuilder.setGroup(group);
        return parentGroupBuilder;
    }

    public MouseConfigBuilderImpl getConfigBuilder()   { return parentGroupBuilder.configBuilder; }
    private boolean hasDictionary()                    { return parentGroupBuilder.hasDictionary(); }
    @Nullable private ConfigDictionary getDictionary() { return parentGroupBuilder.getDictionary(); }
}