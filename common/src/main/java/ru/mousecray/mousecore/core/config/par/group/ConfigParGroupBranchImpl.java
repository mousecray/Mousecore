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
import ru.mousecray.mousecore.api.config.par.group.ConfigParGroupBranch;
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
import java.util.concurrent.atomic.AtomicReferenceFieldUpdater;

@FieldsAreNonnullByDefault
@MethodReturnsNonnullByDefault
@ParametersAreNonnullByDefault
public class ConfigParGroupBranchImpl<VAL extends CustomType<?>, TARGET extends CustomType<?>>
        extends ConfigParGroupImpl<VAL> implements ConfigParGroupBranch<VAL, TARGET> {

    @SuppressWarnings("rawtypes")
    private static final AtomicReferenceFieldUpdater<ConfigParGroupBranchImpl, DisplayName> MATCH_NAME_UPDATER =
            AtomicReferenceFieldUpdater.newUpdater(ConfigParGroupBranchImpl.class, DisplayName.class, "matchValName");
    @SuppressWarnings("rawtypes")
    private static final AtomicReferenceFieldUpdater<ConfigParGroupBranchImpl, DisplayName> ELSE_NAME_UPDATER  =
            AtomicReferenceFieldUpdater.newUpdater(ConfigParGroupBranchImpl.class, DisplayName.class, "elseValName");
    @SuppressWarnings("rawtypes")
    private static final AtomicReferenceFieldUpdater<ConfigParGroupBranchImpl, DisplayName> COND_NAME_UPDATER  =
            AtomicReferenceFieldUpdater.newUpdater(ConfigParGroupBranchImpl.class, DisplayName.class, "conditionParName");
    @SuppressWarnings("rawtypes")
    private static final AtomicReferenceFieldUpdater<ConfigParGroupBranchImpl, DisplayName> LIST_NAME_UPDATER  =
            AtomicReferenceFieldUpdater.newUpdater(ConfigParGroupBranchImpl.class, DisplayName.class, "listParName");

    protected volatile           DisplayName matchValName;
    protected volatile           DisplayName elseValName;
    protected volatile           DisplayName conditionParName;
    @Nullable protected volatile DisplayName listParName;

    @Nullable private final ConfigLocaleType matchLocaleType;
    @Nullable private final ConfigLocaleType elseLocaleType;
    @Nullable private final ConfigLocaleType conditionLocaleType;
    @Nullable private final ConfigLocaleType listLocaleType;

    public ConfigParGroupBranchImpl(
            DisplayName name,
            @Nullable ConfigParDisablerImpl disablePar,
            Pair<DisplayName, ? extends ConfigValImpl<VAL>> matchVal,
            @Nullable ConfigLocaleType matchLocaleType,
            Pair<DisplayName, ? extends ConfigValImpl<VAL>> elseVal,
            @Nullable ConfigLocaleType elseLocaleType,
            @Nullable String comment,
            Pair<DisplayName, ConfigValConditionImpl<TARGET>> conditionPar,
            @Nullable ConfigLocaleType conditionLocaleType,
            @Nullable Pair<DisplayName, ? extends ConfigValListImpl<? extends CustomType<?>, TARGET, ? extends ListType<?, TARGET>>> listPar,
            @Nullable ConfigLocaleType listLocaleType
    ) {
        super(name, disablePar, matchVal, comment, buildValuesMap(elseVal, conditionPar, listPar));
        matchValName = matchVal.getKey();
        elseValName = elseVal.getKey();
        conditionParName = conditionPar.getKey();
        listParName = listPar != null ? listPar.getKey() : null;

        this.matchLocaleType = matchLocaleType;
        this.elseLocaleType = elseLocaleType;
        this.conditionLocaleType = conditionLocaleType;
        this.listLocaleType = listLocaleType;
    }

    private static <VAL extends CustomType<?>, TARGET extends CustomType<?>> Map<DisplayName, ConfigValImpl<? extends CustomType<?>>> buildValuesMap(
            Pair<DisplayName, ? extends ConfigValImpl<VAL>> elseVal,
            Pair<DisplayName, ConfigValConditionImpl<TARGET>> conditionPar,
            @Nullable Pair<DisplayName, ? extends ConfigValListImpl<? extends CustomType<?>, TARGET, ? extends ListType<?, TARGET>>> listPar
    ) {
        Map<DisplayName, ConfigValImpl<? extends CustomType<?>>> map = new LinkedHashMap<>();
        map.put(elseVal.getKey(), elseVal.getValue());
        map.put(conditionPar.getKey(), conditionPar.getValue());
        if (listPar != null) map.put(listPar.getKey(), listPar.getValue());
        return map;
    }

    public void updateMatchLocalizations(Map<ConfigLang, String> translations) {
        MATCH_NAME_UPDATER.updateAndGet(this, cur -> applyCustomLocalizations(cur, translations));
    }

    public void updateElseLocalizations(Map<ConfigLang, String> translations) {
        ELSE_NAME_UPDATER.updateAndGet(this, cur -> applyCustomLocalizations(cur, translations));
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

            MATCH_NAME_UPDATER.updateAndGet(this, cur -> resolveDynamicSlot(cur, matchLocaleType, dict, active, fallback));
            ELSE_NAME_UPDATER.updateAndGet(this, cur -> resolveDynamicSlot(cur, elseLocaleType, dict, active, fallback));
            COND_NAME_UPDATER.updateAndGet(this, cur -> resolveDynamicSlot(cur, conditionLocaleType, dict, active, fallback));
            LIST_NAME_UPDATER.updateAndGet(this, cur -> cur != null ? resolveDynamicSlot(cur, listLocaleType, dict, active, fallback) : null);
        }
    }

    @SuppressWarnings("unchecked")
    @Override
    public VAL resolve(@Nullable TARGET conditionTarget) {
        return readLocked(() -> {
            if (isDisabled()) return getElseValue();
            ConfigValConditionImpl<TARGET> cond = (ConfigValConditionImpl<TARGET>) getConfigVal(conditionParName);
            return (cond != null && cond.test(conditionTarget)) ? getMatchValue() : getElseValue();
        });
    }

    @Override public VAL getMainValue()  { return getConfigVal().getValue(); }
    @Override public VAL getMatchValue() { return getMainValue(); }

    @SuppressWarnings("unchecked")
    @Override public VAL getElseValue() {
        ConfigValImpl<VAL> val = (ConfigValImpl<VAL>) getConfigVal(elseValName);
        return val != null ? val.getValue() : getMainValue();
    }
}