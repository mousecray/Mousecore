/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.core.config.val.logic;

import org.apache.commons.lang3.tuple.Pair;
import ru.mousecray.mousecore.api.DisplayName;
import ru.mousecray.mousecore.api.VariableValue;
import ru.mousecray.mousecore.api.anno.FieldsAreNonnullByDefault;
import ru.mousecray.mousecore.api.anno.MethodReturnsNonnullByDefault;
import ru.mousecray.mousecore.api.config.utils.ConfigDictionary;
import ru.mousecray.mousecore.api.config.utils.ConfigLocaleType;
import ru.mousecray.mousecore.api.config.utils.Constraint;
import ru.mousecray.mousecore.api.config.utils.PredefinedValue;
import ru.mousecray.mousecore.api.config.val.ILocaleType;
import ru.mousecray.mousecore.api.config.val.base.ConfigValSimpleList;
import ru.mousecray.mousecore.api.config.val.logic.ConfigValCondition;
import ru.mousecray.mousecore.api.customtype.CustomType;
import ru.mousecray.mousecore.api.customtype.ListType;
import ru.mousecray.mousecore.api.customtype.type.IValType;
import ru.mousecray.mousecore.api.customtype.type.ValType;
import ru.mousecray.mousecore.api.customtype.values.logic.ConditionType;
import ru.mousecray.mousecore.api.log.ConsoleColor;
import ru.mousecray.mousecore.api.log.LogPrefixes;
import ru.mousecray.mousecore.api.utils.MouseCollections;
import ru.mousecray.mousecore.core.config.MouseConfigImpl;
import ru.mousecray.mousecore.core.config.utils.PredefinedValueImpl;
import ru.mousecray.mousecore.core.config.val.base.ConfigValOtherImpl;

import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.function.Supplier;

@ParametersAreNonnullByDefault
@MethodReturnsNonnullByDefault
@FieldsAreNonnullByDefault
public class ConfigValConditionImpl<V extends CustomType<?>> extends ConfigValOtherImpl<ConditionType<ListType<?, V>, V>> implements ConfigValCondition<V> {
    @Nullable protected final    String                   pathToParList;
    @Nullable protected volatile Supplier<ListType<?, V>> listSupplier;
    @Nullable private volatile   ListType<?, V>           cachedList;
    protected final              IValType                 listComponentType;
    @Nullable protected final    String                   stringAny;
    @Nullable protected final    String                   stringNone;
    @Nullable protected final    String                   stringUseList;

    private final boolean                                                 useDictionaryThreshold;
    private final boolean                                                 useDictionaryUseList;
    private final List<PredefinedValue<ConditionType<ListType<?, V>, V>>> staticConfigureValues;

    @SafeVarargs
    private ConfigValConditionImpl(
            IValType listComponentType,
            @Nullable String specificDataType,
            boolean enableThreshold,
            boolean useDictionaryThreshold,
            boolean useDictionaryUseList,
            ConditionType<ListType<?, V>, V> defaultValue,
            ConditionType<ListType<?, V>, V> disabledValue,
            @Nullable String pathToParList, @Nullable Supplier<ListType<?, V>> listSupplier,
            @Nullable String stringAny, @Nullable String stringNone, @Nullable String stringUseList,
            @Nullable List<Pair<DisplayName, DisplayName>> additionalThreshold,
            @Nullable List<DisplayName> additionalUseList,
            @Nullable Constraint<? extends CustomType<?>>[] constraints,
            @Nullable PredefinedValue<ConditionType<ListType<?, V>, V>>... configureValues
    ) {
        super(
                Objects.requireNonNull(defaultValue),
                Objects.requireNonNull(disabledValue),
                specificDataType,
                constraints,
                genValues(
                        enableThreshold, pathToParList != null || listSupplier != null, stringAny,
                        stringNone, stringUseList, additionalThreshold, additionalUseList, configureValues
                )
        );
        this.pathToParList = pathToParList;
        this.listSupplier = listSupplier;
        this.listComponentType = Objects.requireNonNull(listComponentType);
        this.stringAny = stringAny;
        this.stringNone = stringNone;
        this.stringUseList = pathToParList != null || listSupplier != null ? stringUseList : null;
        this.useDictionaryThreshold = useDictionaryThreshold;
        this.useDictionaryUseList = useDictionaryUseList;

        PredefinedValue<ConditionType<ListType<?, V>, V>>[] baseArr = genValues(
                enableThreshold, pathToParList != null || listSupplier != null, stringAny,
                stringNone, stringUseList, null, null, configureValues
        );
        staticConfigureValues = baseArr != null ? List.of(baseArr) : List.of();
    }

    @SafeVarargs
    public ConfigValConditionImpl(
            IValType listComponentType,
            @Nullable String specificDataType,
            boolean enableThreshold,
            boolean useDictionaryThreshold,
            boolean useDictionaryUseList,
            ConditionType<ListType<?, V>, V> defaultValue,
            ConditionType<ListType<?, V>, V> disabledValue,
            @Nullable Supplier<ListType<?, V>> listSupplier,
            @Nullable String stringAny, @Nullable String stringNone, @Nullable String stringUseList,
            @Nullable List<Pair<DisplayName, DisplayName>> additionalThreshold,
            @Nullable List<DisplayName> additionalUseList,
            @Nullable Constraint<? extends CustomType<?>>[] constraints,
            @Nullable PredefinedValue<ConditionType<ListType<?, V>, V>>... configureValues
    ) {
        this(
                listComponentType, specificDataType, enableThreshold,
                useDictionaryThreshold, useDictionaryUseList,
                defaultValue, disabledValue, null,
                listSupplier, stringAny, stringNone, stringUseList, additionalThreshold, additionalUseList,
                constraints, configureValues
        );
    }

    @SafeVarargs
    public ConfigValConditionImpl(
            IValType listComponentType,
            @Nullable String specificDataType,
            boolean enableThreshold,
            boolean useDictionaryThreshold,
            boolean useDictionaryUseList,
            ConditionType<ListType<?, V>, V> defaultValue,
            ConditionType<ListType<?, V>, V> disabledValue,
            @Nullable String pathToParList,
            @Nullable String stringAny, @Nullable String stringNone, @Nullable String stringUseList,
            @Nullable List<Pair<DisplayName, DisplayName>> additionalThreshold,
            @Nullable List<DisplayName> additionalUseList,
            @Nullable Constraint<? extends CustomType<?>>[] constraints,
            @Nullable PredefinedValue<ConditionType<ListType<?, V>, V>>... configureValues
    ) {
        this(
                listComponentType, specificDataType, enableThreshold,
                useDictionaryThreshold, useDictionaryUseList,
                defaultValue, disabledValue, pathToParList,
                null, stringAny, stringNone, stringUseList, additionalThreshold, additionalUseList,
                constraints, configureValues
        );
    }

    @Nullable
    protected static <V extends CustomType<?>> PredefinedValue<ConditionType<ListType<?, V>, V>>[] genValues(
            boolean tv, boolean lv,
            @Nullable String stringAny, @Nullable String stringNone, @Nullable String stringUseList,
            @Nullable List<Pair<DisplayName, DisplayName>> additionalThreshold,
            @Nullable List<DisplayName> additionalUseList,
            @Nullable PredefinedValue<ConditionType<ListType<?, V>, V>>... predefinedValues
    ) {
        predefinedValues = MouseCollections.map(
                val -> val.getValue() != null ? val : new PredefinedValueImpl<>(
                        val.getName(),
                        ConditionType.NONE(
                                stringNone != null ? stringNone : ConfigLocaleType.NONE_VARIANT.getDisplayName()
                        )
                ),
                true, predefinedValues
        );

        List<PredefinedValue<ConditionType<ListType<?, V>, V>>> list = new ArrayList<>();
        if (tv) {
            list.add(new PredefinedValueImpl<>(
                    new DisplayName("+", "+"),
                    ConditionType.ANY(stringAny != null ? stringAny : ConfigLocaleType.ANY_VARIANT.getDisplayName())));
            list.add(new PredefinedValueImpl<>(
                    new DisplayName("-", "-"),
                    ConditionType.NONE(stringNone != null ? stringNone : ConfigLocaleType.NONE_VARIANT.getDisplayName())));
        }
        if (additionalThreshold != null) {
            for (Pair<DisplayName, DisplayName> pair : additionalThreshold) {
                list.add(new PredefinedValueImpl<>(
                        pair.getLeft(),
                        ConditionType.ANY(stringAny != null ? stringAny : ConfigLocaleType.ANY_VARIANT.getDisplayName())));
                list.add(new PredefinedValueImpl<>(
                        pair.getRight(),
                        ConditionType.NONE(stringNone != null ? stringNone : ConfigLocaleType.NONE_VARIANT.getDisplayName())));
            }
        }
        if (lv) {
            list.add(new PredefinedValueImpl<>(
                    new DisplayName("*", "*"),
                    ConditionType.create(
                            (l, val) -> l != null && l.containsOriginalValue(val),
                            stringUseList != null ? stringUseList : ConfigLocaleType.LIST_VARIANT.getDisplayName()
                    )));
        }
        if (additionalUseList != null) {
            for (DisplayName name : additionalUseList) {
                list.add(new PredefinedValueImpl<>(
                        name,
                        ConditionType.create(
                                (l, val) -> l != null && l.containsOriginalValue(val),
                                stringUseList != null ? stringUseList : ConfigLocaleType.LIST_VARIANT.getDisplayName()
                        )));
            }
        }
        return list.isEmpty() ? predefinedValues
                : MouseCollections.addAll(PredefinedValue.class, predefinedValues, list);
    }

    private void syncDictionaryConfigureValues(ConfigDictionary dict) {
        if (!useDictionaryThreshold && !useDictionaryUseList) return;

        String anyStr  = stringAny != null ? stringAny : dict.getLocaleForLocale(ConfigLocaleType.ANY_VARIANT);
        String noneStr = stringNone != null ? stringNone : dict.getLocaleForLocale(ConfigLocaleType.NONE_VARIANT);
        String listStr = stringUseList != null ? stringUseList : dict.getLocaleForLocale(ConfigLocaleType.LIST_VARIANT);

        List<PredefinedValue<ConditionType<ListType<?, V>, V>>> refreshed = new ArrayList<>(staticConfigureValues.size() + 8);
        refreshed.addAll(staticConfigureValues);

        if (useDictionaryThreshold) {
            List<Pair<DisplayName, DisplayName>> thresholds = dict.getLocalizedDefThresholdForType(ValType.SIMPLE_CONDITION);
            for (Pair<DisplayName, DisplayName> pair : thresholds) {
                refreshed.add(new PredefinedValueImpl<>(pair.getLeft(), ConditionType.ANY(anyStr)));
                refreshed.add(new PredefinedValueImpl<>(pair.getRight(), ConditionType.NONE(noneStr)));
            }
        }

        if (useDictionaryUseList && (pathToParList != null || listSupplier != null)) {
            List<DisplayName> useLists = dict.getLocalizedDefUseListForType(ValType.SIMPLE_CONDITION);
            for (DisplayName name : useLists) {
                refreshed.add(new PredefinedValueImpl<>(
                        name,
                        ConditionType.create((l, val) -> l != null && l.containsOriginalValue(val), listStr)
                ));
            }
        }

        configureValues.clear();
        configureValues.addAll(refreshed);
    }

    @Nullable @Override public String getPathToParList()        { return pathToParList; }
    @Override public IValType getListComponentType()            { return listComponentType; }
    @Nullable public Supplier<ListType<?, V>> getListSupplier() { return listSupplier; }

    @Override
    public boolean test(V value) {
        ReentrantReadWriteLock lock = getSyncLock();
        if (lock == null) {
            Supplier<ListType<?, V>> sup = listSupplier;
            return getEffectiveValueUnsafe().test(sup != null ? sup.get() : null, value);
        }
        lock.readLock().lock();
        try {
            Supplier<ListType<?, V>> sup = listSupplier;
            return getEffectiveValueUnsafe().test(sup != null ? sup.get() : null, value);
        } finally {
            lock.readLock().unlock();
        }
    }

    @Override
    protected VariableValue<ConditionType<ListType<?, V>, V>> parseValue(@Nullable String value) {
        return VariableValue.create();
    }

    @Override
    public void onConfigAttached(MouseConfigImpl config) {
        syncDictionaryConfigureValues(config.getDictionary());
        super.onConfigAttached(config);
    }

    @SuppressWarnings({ "DataFlowIssue", "unchecked", "rawtypes" })
    @Override
    public void onReloadCache() {
        if (hasConfig()) {
            syncDictionaryConfigureValues(getConfig().getDictionary());
        }
        super.onReloadCache();

        cachedList = null;

        if (pathToParList != null) {
            ConfigValSimpleList<CustomType<?>> list = getConfig().getListVal(pathToParList);
            if (list != null && listComponentType == list.getListComponentType()) {
                ListType var = list.getList();
                cachedList = (ListType<?, V>) var;
                listSupplier = () -> cachedList;
                return;
            }
            if (hasLogger()) {
                getLogger().atWarn()
                        .withPrefix(LogPrefixes.CONFIG)
                        .withStyle(ConsoleColor.YELLOW_BG)
                        .log("'{0}' is not found or incompatible type for ConfigValCondition '{1}'",
                                pathToParList, owner != null ? owner.getName() : "unknown");
            }
        } else if (listSupplier != null) {
            ListType<?, V> list = listSupplier.get();
            if (list != null) cachedList = list;
            else if (hasLogger()) {
                getLogger().atWarn()
                        .withPrefix(LogPrefixes.CONFIG)
                        .withStyle(ConsoleColor.YELLOW_BG)
                        .log("listSupplier returns null for ConfigValCondition '{0}'",
                                owner != null ? owner.getName() : "unknown");
            }
        }
    }

    @Override public ILocaleType getConstraintsLocaleType() { return ConfigLocaleType.VARIANTS; }
}