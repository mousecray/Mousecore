/*******************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 ******************************************************************************/

package ru.mousecray.mousecore.core.config.val.base;

import org.apache.commons.lang3.tuple.Pair;
import org.apache.commons.lang3.tuple.Triple;
import ru.mousecray.mousecore.api.DisplayName;
import ru.mousecray.mousecore.api.VariableValue;
import ru.mousecray.mousecore.api.anno.FieldsAreNonnullByDefault;
import ru.mousecray.mousecore.api.anno.MethodReturnsNonnullByDefault;
import ru.mousecray.mousecore.api.config.utils.ConfigDictionary;
import ru.mousecray.mousecore.api.config.utils.ConfigLocaleType;
import ru.mousecray.mousecore.api.config.utils.Constraint;
import ru.mousecray.mousecore.api.config.utils.PredefinedValue;
import ru.mousecray.mousecore.api.config.val.ILocaleType;
import ru.mousecray.mousecore.api.config.val.base.ConfigNumberVal;
import ru.mousecray.mousecore.api.customtype.CustomType;
import ru.mousecray.mousecore.api.customtype.NumberType;
import ru.mousecray.mousecore.api.customtype.op.CustomArithmetic;
import ru.mousecray.mousecore.api.customtype.range.RangeContainer;
import ru.mousecray.mousecore.api.utils.MouseNumbers;
import ru.mousecray.mousecore.core.config.MouseConfigImpl;
import ru.mousecray.mousecore.core.config.utils.PredefinedValueImpl;
import ru.mousecray.mousecore.core.config.val.ConfigValImpl;

import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import static ru.mousecray.mousecore.api.VariableValue.create;

@FieldsAreNonnullByDefault
@MethodReturnsNonnullByDefault
@ParametersAreNonnullByDefault
public abstract class ConfigValNumberImpl<
        T extends NumberType<?>
        > extends ConfigValImpl<T> implements ConfigNumberVal<T> {
    private final RangeContainer<T>                range;
    private final Function<CustomArithmetic<T>, T> actionIfNotEqualConstraint;
    private final boolean                          useDictionaryThreshold;
    private final boolean                          useDictionaryStandard;
    private final List<PredefinedValue<T>>         staticConfigureValues;

    protected ConfigValNumberImpl(
            T defaultValue, T disabledValue, RangeContainer<T> range, @Nullable String specificDataType,
            @Nullable Function<CustomArithmetic<T>, T> actionIfNotEqualConstraint,
            boolean useDictionaryThreshold,
            boolean useDictionaryStandard,
            List<PredefinedValue<T>> staticConfigureValues,
            @Nullable Constraint<? extends CustomType<?>>[] constraints,
            @Nullable PredefinedValue<T>[] allConfigureValues
    ) {
        super(
                checkValue(range, defaultValue, "defaultValue"),
                checkValue(range, disabledValue, "disabledValue"),
                val -> specificDataType, constraints, allConfigureValues
        );
        this.range = range;
        this.actionIfNotEqualConstraint = actionIfNotEqualConstraint == null
                ? arithmetic -> (T) arithmetic.decrement()
                : actionIfNotEqualConstraint;
        this.useDictionaryThreshold = useDictionaryThreshold;
        this.useDictionaryStandard = useDictionaryStandard;
        this.staticConfigureValues = List.copyOf(staticConfigureValues);
    }

    @SafeVarargs
    protected ConfigValNumberImpl(
            T defaultValue, T disabledValue, RangeContainer<T> range, @Nullable String specificDataType,
            @Nullable Function<CustomArithmetic<T>, T> actionIfNotEqualConstraint,
            boolean enableThresholdConfig, boolean enableStandardConfig,
            boolean useDictionaryThreshold, boolean useDictionaryStandard,
            T minThresholdVal, T nullVal, @Nullable Triple<T, T, T> stdValues,
            @Nullable List<Pair<DisplayName, DisplayName>> additionalThreshold,
            @Nullable List<Triple<DisplayName, DisplayName, DisplayName>> additionalStandard,
            @Nullable Constraint<? extends CustomType<?>>[] constraints,
            @Nullable PredefinedValue<T>... configureValues
    ) {
        this(
                defaultValue, disabledValue, range, specificDataType, actionIfNotEqualConstraint,
                useDictionaryThreshold, useDictionaryStandard,
                buildStaticValues(enableThresholdConfig, enableStandardConfig, defaultValue, minThresholdVal, nullVal, stdValues, configureValues),
                minThresholdVal, stdValues, additionalThreshold, additionalStandard, constraints
        );
    }

    private ConfigValNumberImpl(
            T defaultValue, T disabledValue, RangeContainer<T> range, @Nullable String specificDataType,
            @Nullable Function<CustomArithmetic<T>, T> actionIfNotEqualConstraint,
            boolean useDictionaryThreshold, boolean useDictionaryStandard,
            List<PredefinedValue<T>> staticList,
            T minThresholdVal, @Nullable Triple<T, T, T> stdValues,
            @Nullable List<Pair<DisplayName, DisplayName>> additionalThreshold,
            @Nullable List<Triple<DisplayName, DisplayName, DisplayName>> additionalStandard,
            @Nullable Constraint<? extends CustomType<?>>[] constraints
    ) {
        this(
                defaultValue, disabledValue, range, specificDataType, actionIfNotEqualConstraint,
                useDictionaryThreshold, useDictionaryStandard, staticList, constraints,
                mergeWithDictionary(staticList, defaultValue, minThresholdVal, stdValues, additionalThreshold, additionalStandard)
        );
    }

    @SafeVarargs
    public static <T extends NumberType<?>> List<PredefinedValue<T>> buildStaticValues(
            boolean tv, boolean sv,
            T def, T min, T nullVal,
            @Nullable Triple<T, T, T> stdValues,
            @Nullable PredefinedValue<T>... predefinedValues
    ) {
        List<PredefinedValue<T>> list = new ArrayList<>();
        if (predefinedValues != null) {
            for (PredefinedValue<T> val : predefinedValues) {
                if (val != null) {
                    list.add(val.getValue() != null ? val : new PredefinedValueImpl<>(val.getName(), nullVal));
                }
            }
        }
        if (tv) {
            list.add(new PredefinedValueImpl<>(new DisplayName("+", "+"), def));
            list.add(new PredefinedValueImpl<>(new DisplayName("-", "-"), min));
        }
        if (sv && stdValues != null) {
            list.add(new PredefinedValueImpl<>(new DisplayName("*", "*"), stdValues.getLeft()));
            list.add(new PredefinedValueImpl<>(new DisplayName("**", "**"), stdValues.getMiddle()));
            list.add(new PredefinedValueImpl<>(new DisplayName("***", "***"), stdValues.getRight()));
        }
        return list;
    }

    @SuppressWarnings("unchecked")
    public static <T extends NumberType<?>> PredefinedValue<T>[] mergeWithDictionary(
            List<PredefinedValue<T>> staticList,
            T def, T min,
            @Nullable Triple<T, T, T> stdValues,
            @Nullable List<Pair<DisplayName, DisplayName>> additionalThreshold,
            @Nullable List<Triple<DisplayName, DisplayName, DisplayName>> additionalStandard
    ) {
        List<PredefinedValue<T>> result = new ArrayList<>(staticList);
        if (additionalThreshold != null) {
            for (Pair<DisplayName, DisplayName> pair : additionalThreshold) {
                result.add(new PredefinedValueImpl<>(pair.getLeft(), def));
                result.add(new PredefinedValueImpl<>(pair.getRight(), min));
            }
        }
        if (additionalStandard != null && stdValues != null) {
            for (Triple<DisplayName, DisplayName, DisplayName> triple : additionalStandard) {
                result.add(new PredefinedValueImpl<>(triple.getLeft(), stdValues.getLeft()));
                result.add(new PredefinedValueImpl<>(triple.getMiddle(), stdValues.getMiddle()));
                result.add(new PredefinedValueImpl<>(triple.getRight(), stdValues.getRight()));
            }
        }
        return result.toArray(new PredefinedValue[0]);
    }

    protected T getThresholdMinValue() { return range.getMinValue(); }

    @Nullable
    protected Triple<T, T, T> getStandardValues() { return null; }

    private void syncDictionaryConfigureValues(ConfigDictionary dict) {
        if (!useDictionaryThreshold && !useDictionaryStandard) return;

        List<PredefinedValue<T>> refreshed = new ArrayList<>(staticConfigureValues.size() + 8);
        refreshed.addAll(staticConfigureValues);

        if (useDictionaryThreshold) {
            T defVal = getDefaultValue();
            T minVal = getThresholdMinValue();
            for (Pair<DisplayName, DisplayName> pair : dict.getLocalizedDefThresholdForType(getType())) {
                refreshed.add(new PredefinedValueImpl<>(pair.getLeft(), defVal));
                refreshed.add(new PredefinedValueImpl<>(pair.getRight(), minVal));
            }
        }

        if (useDictionaryStandard) {
            Triple<T, T, T> std = getStandardValues();
            if (std != null) {
                for (Triple<DisplayName, DisplayName, DisplayName> triple : dict.getLocalizedDefStandardForType(getType())) {
                    refreshed.add(new PredefinedValueImpl<>(triple.getLeft(), std.getLeft()));
                    refreshed.add(new PredefinedValueImpl<>(triple.getMiddle(), std.getMiddle()));
                    refreshed.add(new PredefinedValueImpl<>(triple.getRight(), std.getRight()));
                }
            }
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

    private static <T extends NumberType<?>> T checkValue(
            RangeContainer<T> range, T value, String valueName
    ) {
        if (!range.isInRange(value)) {
            throw new IllegalStateException("ConfigValNumberImpl got " + valueName + " that not in valid range");
        }
        return value;
    }

    protected T getNumber()                         { return getValue(); }

    @Override public double getDouble()             { return getNumber().asDouble(); }
    @Override public float getFloat()               { return MouseNumbers.toFloatExact(getDouble()); }

    @Override public long getLong()                 { return getNumber().asLong(); }
    @Override public int getInt()                   { return Math.toIntExact(getLong()); }
    @Override public short getShort()               { return MouseNumbers.toShortExact(getLong()); }
    @Override public byte getByte()                 { return MouseNumbers.toByteExact(getLong()); }

    protected void setNumber(@Nullable T value)     { setValue(value); }

    @Override public void setDouble(double value)   { setNumber(getNumber().createType(value)); }
    @Override public void setFloat(float value)     { setNumber(getNumber().createType(value)); }

    @Override public void setLong(long value)       { setNumber(getNumber().createType(value)); }
    @Override public void setInt(int value)         { setNumber(getNumber().createType(value)); }
    @Override public void setShort(short value)     { setNumber(getNumber().createType(value)); }
    @Override public void setByte(byte value)       { setNumber(getNumber().createType(value)); }

    @Override public boolean isInRange(T other)     { return getRange().isInRange(other); }
    @Override public RangeContainer<T> getRange()   { return range; }
    @Override public VariableValue<T> getMinValue() { return getRange().isEmpty() ? create() : create(getRange().getMinValue()); }
    @Override public VariableValue<T> getMaxValue() { return getRange().isEmpty() ? create() : create(getRange().getMaxValue()); }

    public ILocaleType getRangeLocaleType()         { return ConfigLocaleType.RANGE; }
    public boolean saveRange()                      { return true; }

    @Override
    protected T adaptValue(T value) {
        if (!isInRange(value)) return getRange().getNearValue(value);
        return super.adaptValue(value);
    }

    @SuppressWarnings("unchecked") @Override
    protected T processValueIfNotEqualConstraint(T value) { return actionIfNotEqualConstraint.apply((CustomArithmetic<T>) value.getArithmeticPipeline()); }

    @Override protected boolean saveDisabledValue() { return false; }
}