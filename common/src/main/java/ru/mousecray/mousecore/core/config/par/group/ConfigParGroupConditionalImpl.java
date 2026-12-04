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
import ru.mousecray.mousecore.api.config.par.group.ConfigParGroupConditional;
import ru.mousecray.mousecore.api.config.utils.ConfigDictionary;
import ru.mousecray.mousecore.api.config.utils.ConfigLang;
import ru.mousecray.mousecore.api.config.utils.ConfigLocaleType;
import ru.mousecray.mousecore.api.customtype.CustomType;
import ru.mousecray.mousecore.api.customtype.ListType;
import ru.mousecray.mousecore.core.config.par.ConfigParDisablerImpl;
import ru.mousecray.mousecore.core.config.val.ConfigValImpl;
import ru.mousecray.mousecore.core.config.val.base.ConfigValListImpl;
import ru.mousecray.mousecore.core.config.val.logic.ConfigValConditionImpl;

import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicReferenceFieldUpdater;

@FieldsAreNonnullByDefault
@MethodReturnsNonnullByDefault
@ParametersAreNonnullByDefault
public class ConfigParGroupConditionalImpl<VAL extends CustomType<?>, TARGET extends CustomType<?>>
        extends ConfigParGroupImpl<VAL> implements ConfigParGroupConditional<VAL, TARGET> {

    @SuppressWarnings("rawtypes")
    private static final AtomicReferenceFieldUpdater<ConfigParGroupConditionalImpl, DisplayName> MAIN_NAME_UPDATER =
            AtomicReferenceFieldUpdater.newUpdater(ConfigParGroupConditionalImpl.class, DisplayName.class, "mainParName");
    @SuppressWarnings("rawtypes")
    private static final AtomicReferenceFieldUpdater<ConfigParGroupConditionalImpl, DisplayName> COND_NAME_UPDATER =
            AtomicReferenceFieldUpdater.newUpdater(ConfigParGroupConditionalImpl.class, DisplayName.class, "conditionParName");
    @SuppressWarnings("rawtypes")
    private static final AtomicReferenceFieldUpdater<ConfigParGroupConditionalImpl, DisplayName> LIST_NAME_UPDATER =
            AtomicReferenceFieldUpdater.newUpdater(ConfigParGroupConditionalImpl.class, DisplayName.class, "listParName");

    protected volatile           DisplayName mainParName;
    protected volatile           DisplayName conditionParName;
    @Nullable protected volatile DisplayName listParName;
    protected final              VAL         fallbackValue;

    @Nullable private final ConfigLocaleType mainLocaleType;
    @Nullable private final ConfigLocaleType conditionLocaleType;
    @Nullable private final ConfigLocaleType listLocaleType;

    public ConfigParGroupConditionalImpl(
            DisplayName name,
            @Nullable ConfigParDisablerImpl disablePar,
            Pair<DisplayName, ? extends ConfigValImpl<VAL>> mainPar,
            @Nullable ConfigLocaleType mainLocaleType,
            VAL fallbackValue,
            @Nullable String comment,
            Pair<DisplayName, ConfigValConditionImpl<TARGET>> conditionPar,
            @Nullable ConfigLocaleType conditionLocaleType,
            @Nullable Pair<DisplayName, ? extends ConfigValListImpl<? extends CustomType<?>, TARGET, ? extends ListType<?, TARGET>>> listPar,
            @Nullable ConfigLocaleType listLocaleType
    ) {
        super(name, disablePar, mainPar, comment, buildValuesMap(conditionPar, listPar));
        mainParName = mainPar.getKey();
        this.fallbackValue = Objects.requireNonNull(fallbackValue);
        conditionParName = conditionPar.getKey();
        listParName = listPar != null ? listPar.getKey() : null;

        this.mainLocaleType = mainLocaleType;
        this.conditionLocaleType = conditionLocaleType;
        this.listLocaleType = listLocaleType;
    }

    private static <TARGET extends CustomType<?>> Map<DisplayName, ConfigValImpl<? extends CustomType<?>>> buildValuesMap(
            Pair<DisplayName, ConfigValConditionImpl<TARGET>> conditionPar,
            @Nullable Pair<DisplayName, ? extends ConfigValListImpl<? extends CustomType<?>, TARGET, ? extends ListType<?, TARGET>>> listPar
    ) {
        Map<DisplayName, ConfigValImpl<? extends CustomType<?>>> map = new LinkedHashMap<>();
        map.put(conditionPar.getKey(), conditionPar.getValue());
        if (listPar != null) map.put(listPar.getKey(), listPar.getValue());
        return map;
    }

    public void updateMainLocalizations(Map<ConfigLang, String> translations) {
        MAIN_NAME_UPDATER.updateAndGet(this, cur -> applyCustomLocalizations(cur, translations));
    }

    public void updateConditionLocalizations(Map<ConfigLang, String> translations) {
        COND_NAME_UPDATER.updateAndGet(this, cur -> applyCustomLocalizations(cur, translations));
    }

    public void updateListLocalizations(Map<ConfigLang, String> translations) {
        LIST_NAME_UPDATER.updateAndGet(this, cur -> cur != null ? applyCustomLocalizations(cur, translations) : null);
    }

    @Override
    protected void refreshActiveDisplayName() {
        super.refreshActiveDisplayName();
        if (config != null) {
            ConfigDictionary dict     = config.getDictionary();
            ConfigLang       active   = dict.getActiveLanguage();
            ConfigLang       fallback = dict.getFallbackLanguage();

            MAIN_NAME_UPDATER.updateAndGet(this, cur -> resolveDynamicSlot(cur, mainLocaleType, dict, active, fallback));
            COND_NAME_UPDATER.updateAndGet(this, cur -> resolveDynamicSlot(cur, conditionLocaleType, dict, active, fallback));
            LIST_NAME_UPDATER.updateAndGet(this, cur -> cur != null ? resolveDynamicSlot(cur, listLocaleType, dict, active, fallback) : null);
        }
    }

    @SuppressWarnings("unchecked")
    @Override
    public VAL getValue(@Nullable TARGET conditionTarget) {
        return readLocked(() -> {
            if (isDisabled()) return fallbackValue;
            ConfigValConditionImpl<TARGET> cond = (ConfigValConditionImpl<TARGET>) getConfigVal(conditionParName);
            return (cond != null && cond.test(conditionTarget)) ? getMainValue() : fallbackValue;
        });
    }

    @Override public VAL getMainValue()     { return getConfigVal().getValue(); }
    @Override public VAL getFallbackValue() { return fallbackValue; }
}