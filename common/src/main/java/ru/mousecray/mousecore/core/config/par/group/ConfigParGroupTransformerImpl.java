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
import ru.mousecray.mousecore.api.config.par.group.ConfigParGroupTransformer;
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
public class ConfigParGroupTransformerImpl<T extends CustomType<?>, CONTEXT extends CustomType<?>>
        extends ConfigParGroupImpl<T> implements ConfigParGroupTransformer<T, CONTEXT> {

    @SuppressWarnings("rawtypes")
    private static final AtomicReferenceFieldUpdater<ConfigParGroupTransformerImpl, DisplayName> REPL_NAME_UPDATER =
            AtomicReferenceFieldUpdater.newUpdater(ConfigParGroupTransformerImpl.class, DisplayName.class, "replacementName");
    @SuppressWarnings("rawtypes")
    private static final AtomicReferenceFieldUpdater<ConfigParGroupTransformerImpl, DisplayName> COND_NAME_UPDATER =
            AtomicReferenceFieldUpdater.newUpdater(ConfigParGroupTransformerImpl.class, DisplayName.class, "conditionParName");
    @SuppressWarnings("rawtypes")
    private static final AtomicReferenceFieldUpdater<ConfigParGroupTransformerImpl, DisplayName> LIST_NAME_UPDATER =
            AtomicReferenceFieldUpdater.newUpdater(ConfigParGroupTransformerImpl.class, DisplayName.class, "listParName");

    protected volatile           DisplayName replacementName;
    protected volatile           DisplayName conditionParName;
    @Nullable protected volatile DisplayName listParName;

    @Nullable private final ConfigLocaleType replacementLocaleType;
    @Nullable private final ConfigLocaleType conditionLocaleType;
    @Nullable private final ConfigLocaleType listLocaleType;

    public ConfigParGroupTransformerImpl(
            DisplayName name,
            @Nullable ConfigParDisablerImpl disablePar,
            Pair<DisplayName, ? extends ConfigValImpl<T>> replacementPar,
            @Nullable ConfigLocaleType replacementLocaleType,
            @Nullable String comment,
            Pair<DisplayName, ConfigValConditionImpl<CONTEXT>> conditionPar,
            @Nullable ConfigLocaleType conditionLocaleType,
            @Nullable Pair<DisplayName, ? extends ConfigValListImpl<? extends CustomType<?>, CONTEXT, ? extends ListType<?, CONTEXT>>> listPar,
            @Nullable ConfigLocaleType listLocaleType
    ) {
        super(name, disablePar, replacementPar, comment, buildValuesMap(conditionPar, listPar));
        replacementName = replacementPar.getKey();
        conditionParName = conditionPar.getKey();
        listParName = listPar != null ? listPar.getKey() : null;

        this.replacementLocaleType = replacementLocaleType;
        this.conditionLocaleType = conditionLocaleType;
        this.listLocaleType = listLocaleType;
    }

    private static <CONTEXT extends CustomType<?>> Map<DisplayName, ConfigValImpl<? extends CustomType<?>>> buildValuesMap(
            Pair<DisplayName, ConfigValConditionImpl<CONTEXT>> conditionPar,
            @Nullable Pair<DisplayName, ? extends ConfigValListImpl<? extends CustomType<?>, CONTEXT, ? extends ListType<?, CONTEXT>>> listPar
    ) {
        Map<DisplayName, ConfigValImpl<? extends CustomType<?>>> map = new LinkedHashMap<>();
        map.put(conditionPar.getKey(), conditionPar.getValue());
        if (listPar != null) map.put(listPar.getKey(), listPar.getValue());
        return map;
    }

    public void updateReplacementLocalizations(Map<ConfigLang, String> translations) {
        REPL_NAME_UPDATER.updateAndGet(this, cur -> applyCustomLocalizations(cur, translations));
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

            REPL_NAME_UPDATER.updateAndGet(this, cur -> resolveDynamicSlot(cur, replacementLocaleType, dict, active, fallback));
            COND_NAME_UPDATER.updateAndGet(this, cur -> resolveDynamicSlot(cur, conditionLocaleType, dict, active, fallback));
            LIST_NAME_UPDATER.updateAndGet(this, cur -> cur != null ? resolveDynamicSlot(cur, listLocaleType, dict, active, fallback) : null);
        }
    }

    @SuppressWarnings("unchecked")
    @Override
    public T transform(T original, @Nullable CONTEXT context) {
        Objects.requireNonNull(original, "Original value cannot be null");
        return readLocked(() -> {
            if (isDisabled()) return original;
            ConfigValConditionImpl<CONTEXT> cond = (ConfigValConditionImpl<CONTEXT>) getConfigVal(conditionParName);
            return (cond != null && cond.test(context)) ? getReplacement() : original;
        });
    }

    @Override public T getMainValue()   { return getConfigVal().getValue(); }
    @Override public T getReplacement() { return getMainValue(); }
}