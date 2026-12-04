/*
 * ******************************************************************************
 *  * Copyright © 2026 mousecray
 *  * Licensed under the GNU Lesser General Public License, Version 3.0
 *  *****************************************************************************
 */

package ru.mousecray.mousecore.core.config.build.val.base;

import org.apache.commons.lang3.tuple.Pair;
import org.apache.commons.lang3.tuple.Triple;
import ru.mousecray.mousecore.api.DisplayName;
import ru.mousecray.mousecore.api.anno.MethodReturnsNonnullByDefault;
import ru.mousecray.mousecore.api.config.build.par.AbstractConfigChildBuilder;
import ru.mousecray.mousecore.api.config.build.val.base.AbstractConfigValueBuilder;
import ru.mousecray.mousecore.api.config.utils.Constraint;
import ru.mousecray.mousecore.api.config.utils.PredefinedValue;
import ru.mousecray.mousecore.api.config.val.ConfigVal;
import ru.mousecray.mousecore.api.customtype.CustomType;
import ru.mousecray.mousecore.api.utils.MouseCollections;
import ru.mousecray.mousecore.core.config.build.par.ConfigParameterBuilderImpl;
import ru.mousecray.mousecore.core.config.utils.PredefinedValueImpl;

import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

@ParametersAreNonnullByDefault
@MethodReturnsNonnullByDefault
public abstract class AbstractConfigValueBuilderImpl<
        BUILDER extends AbstractConfigChildBuilder, CONFIG_VAL_TYPE extends ConfigVal, VAL_TYPE extends CustomType<?>,
        SELF extends AbstractConfigValueBuilder<BUILDER, CONFIG_VAL_TYPE, VAL_TYPE, SELF>
        > implements AbstractConfigValueBuilder<BUILDER, CONFIG_VAL_TYPE, VAL_TYPE, SELF> {
    protected final     BUILDER                                        parBuilder;
    protected final     Consumer<CONFIG_VAL_TYPE>                      onComplete;
    protected           VAL_TYPE                                       defaultValue;
    protected           VAL_TYPE                                       disabledValue;
    protected @Nullable ArrayList<PredefinedValue<VAL_TYPE>>           configureValues;
    protected @Nullable ArrayList<Constraint<? extends CustomType<?>>> constraints;

    protected boolean disableDictionaryThreshold   = false;
    protected boolean disableDictionaryStandard    = false;
    protected boolean enableThresholdConfiguration = false;
    protected boolean enableStandardConfiguration  = false;

    protected AbstractConfigValueBuilderImpl(
            BUILDER parBuilder, VAL_TYPE defaultValue, VAL_TYPE disabledValue, Consumer<CONFIG_VAL_TYPE> onComplete
    ) {
        this.parBuilder = parBuilder;
        this.defaultValue = defaultValue;
        this.disabledValue = disabledValue;
        this.onComplete = onComplete;
    }

    @Override public SELF setDefaultValue(VAL_TYPE defaultValue) {
        this.defaultValue = Objects.requireNonNull(defaultValue);
        return self();
    }

    @Override public SELF setDisabledValue(VAL_TYPE disabledValue) {
        this.disabledValue = Objects.requireNonNull(disabledValue);
        return self();
    }

    @Override public SELF addConfigureValue(DisplayName name, VAL_TYPE value) {
        Objects.requireNonNull(name);
        Objects.requireNonNull(value);
        if (configureValues == null) configureValues = new ArrayList<>();
        configureValues.add(new PredefinedValueImpl<>(name, value));
        return self();
    }

    @Override public SELF addConfigureValue(String internalName, String displayName, VAL_TYPE value) {
        return addConfigureValue(new DisplayName(internalName, displayName), value);
    }

    @Override public SELF addConfigureValueKey(String internalName, String translationKey, VAL_TYPE value) {
        Objects.requireNonNull(internalName);
        Objects.requireNonNull(translationKey);
        Objects.requireNonNull(value);

        PredefinedValueImpl<VAL_TYPE> pv = new PredefinedValueImpl<>(new DisplayName(internalName, translationKey), value);
        if (configureValues == null) configureValues = new ArrayList<>();
        configureValues.add(pv);

        ((ConfigParameterBuilderImpl) parBuilder).configBuilder.requestTranslation(translationKey, translations -> {
            if (!translations.isEmpty()) {
                pv.updateName(current -> current.withLocalizations(translations));
            }
        });
        return self();
    }

    @Override public SELF addConfigureValueKey(String translationKey, VAL_TYPE value) {
        return addConfigureValueKey(translationKey, translationKey, value);
    }

    @Override public SELF addConstraint(Constraint value) {
        Objects.requireNonNull(value);
        if (constraints == null) constraints = new ArrayList<>();
        constraints.add(value);
        return self();
    }

    @SuppressWarnings("DataFlowIssue") @Nullable
    protected List<Pair<DisplayName, DisplayName>> genDictionaryThreshold() {
        ConfigParameterBuilderImpl pbi = (ConfigParameterBuilderImpl) parBuilder;
        return disableDictionaryThreshold ? null
                : pbi.hasDictionary()
                ? pbi.getDictionary().getLocalizedDefThresholdForType(defaultValue.getValType()) : null;
    }

    @SuppressWarnings("DataFlowIssue") @Nullable
    protected List<Triple<DisplayName, DisplayName, DisplayName>> genDictionaryStandard() {
        ConfigParameterBuilderImpl pbi = (ConfigParameterBuilderImpl) parBuilder;
        return disableDictionaryStandard ? null
                : pbi.hasDictionary()
                ? pbi.getDictionary().getLocalizedDefStandardForType(defaultValue.getValType()) : null;
    }

    @Nullable
    protected Constraint<? extends CustomType<?>>[] genConstraints() { return MouseCollections.toArray(constraints, Constraint.class); }

    @Nullable
    protected PredefinedValue<VAL_TYPE>[] genConfigure() { return MouseCollections.toArray(configureValues, PredefinedValue.class); }

    @SuppressWarnings("unchecked") protected SELF self() { return (SELF) this; }
}