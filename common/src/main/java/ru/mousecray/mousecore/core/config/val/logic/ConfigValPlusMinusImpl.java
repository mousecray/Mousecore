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
import ru.mousecray.mousecore.api.config.utils.ConfigDictionary;
import ru.mousecray.mousecore.api.config.utils.Constraint;
import ru.mousecray.mousecore.api.config.utils.PredefinedValue;
import ru.mousecray.mousecore.api.config.val.logic.ConfigValPlusMinus;
import ru.mousecray.mousecore.api.customtype.CustomType;
import ru.mousecray.mousecore.api.customtype.values.logic.PlusMinusType;
import ru.mousecray.mousecore.api.error.ValueFormatException;
import ru.mousecray.mousecore.core.config.MouseConfigImpl;
import ru.mousecray.mousecore.core.config.utils.PredefinedValueImpl;
import ru.mousecray.mousecore.core.config.val.base.ConfigValLogicalImpl;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

public class ConfigValPlusMinusImpl extends ConfigValLogicalImpl<PlusMinusType> implements ConfigValPlusMinus {
    private final boolean                              useDictionaryThreshold;
    private final List<PredefinedValue<PlusMinusType>> staticConfigureValues;

    @SafeVarargs
    public ConfigValPlusMinusImpl(
            PlusMinusType defaultValue, PlusMinusType disabledValue,
            boolean useDictionaryThreshold,
            @Nullable Constraint<? extends CustomType<?>>[] constraints,
            @Nullable List<Pair<DisplayName, DisplayName>> additionalThreshold,
            @Nullable PredefinedValue<PlusMinusType>... configureValues
    ) {
        this(
                defaultValue, disabledValue, useDictionaryThreshold,
                buildStaticValues(configureValues),
                constraints, additionalThreshold
        );
    }

    private ConfigValPlusMinusImpl(
            PlusMinusType defaultValue, PlusMinusType disabledValue,
            boolean useDictionaryThreshold,
            List<PredefinedValue<PlusMinusType>> staticList,
            @Nullable Constraint<? extends CustomType<?>>[] constraints,
            @Nullable List<Pair<DisplayName, DisplayName>> additionalThreshold
    ) {
        super(
                defaultValue, disabledValue,
                "+/-", constraints,
                mergeWithDictionary(staticList, additionalThreshold)
        );
        this.useDictionaryThreshold = useDictionaryThreshold;
        staticConfigureValues = List.copyOf(staticList);
    }

    @SafeVarargs
    private static List<PredefinedValue<PlusMinusType>> buildStaticValues(
            @Nullable PredefinedValue<PlusMinusType>... predefinedValues
    ) {
        List<PredefinedValue<PlusMinusType>> list = new ArrayList<>();
        if (predefinedValues != null) {
            for (PredefinedValue<PlusMinusType> val : predefinedValues) {
                if (val != null) {
                    list.add(val.getValue() != null ? val : new PredefinedValueImpl<>(val.getName(), PlusMinusType.NULL));
                }
            }
        }
        return list;
    }

    @SuppressWarnings("unchecked")
    private static PredefinedValue<PlusMinusType>[] mergeWithDictionary(
            List<PredefinedValue<PlusMinusType>> staticList,
            @Nullable List<Pair<DisplayName, DisplayName>> additionalThreshold
    ) {
        List<PredefinedValue<PlusMinusType>> list = new ArrayList<>(staticList);
        if (additionalThreshold != null) {
            for (Pair<DisplayName, DisplayName> pair : additionalThreshold) {
                list.add(new PredefinedValueImpl<>(pair.getLeft(), PlusMinusType.TRUE));
                list.add(new PredefinedValueImpl<>(pair.getRight(), PlusMinusType.FALSE));
            }
        }
        return list.toArray(new PredefinedValue[0]);
    }

    private void syncDictionaryConfigureValues(ConfigDictionary dict) {
        if (!useDictionaryThreshold) return;

        List<PredefinedValue<PlusMinusType>> refreshed = new ArrayList<>(staticConfigureValues.size() + 4);
        refreshed.addAll(staticConfigureValues);

        for (Pair<DisplayName, DisplayName> pair : dict.getLocalizedDefThresholdForType(getType())) {
            refreshed.add(new PredefinedValueImpl<>(pair.getLeft(), PlusMinusType.TRUE));
            refreshed.add(new PredefinedValueImpl<>(pair.getRight(), PlusMinusType.FALSE));
        }

        configureValues.clear();
        configureValues.addAll(refreshed);
    }

    @Override
    public void onConfigAttached(MouseConfigImpl config) {
        syncDictionaryConfigureValues(config.getDictionary());
        super.onConfigAttached(config);
    }

    @Override
    public void onReloadCache() {
        if (hasConfig()) {
            syncDictionaryConfigureValues(getConfig().getDictionary());
        }
        super.onReloadCache();
    }

    @Nonnull @Override
    protected VariableValue<PlusMinusType> parseValue(@Nullable String value) {
        try {
            return VariableValue.create(CustomType.parse(PlusMinusType.class, value));
        } catch (ValueFormatException ignore) { return VariableValue.create(); }
    }

    @Override protected boolean saveRules() { return false; }
}