/*
 * ******************************************************************************
 *  * Copyright © 2026 mousecray
 *  * Licensed under the GNU Lesser General Public License, Version 3.0
 *  *****************************************************************************
 */

package ru.mousecray.mousecore.core.config.build.struct;

import ru.mousecray.mousecore.api.DisplayName;
import ru.mousecray.mousecore.api.anno.MethodReturnsNonnullByDefault;
import ru.mousecray.mousecore.api.config.build.par.AbstractConfigChildBuilder;
import ru.mousecray.mousecore.api.config.build.struct.ConfigDisablerBuilder;
import ru.mousecray.mousecore.api.config.utils.ConfigLang;
import ru.mousecray.mousecore.api.config.utils.Constraint;
import ru.mousecray.mousecore.api.config.utils.PredefinedValue;
import ru.mousecray.mousecore.api.customtype.type.ValType;
import ru.mousecray.mousecore.api.customtype.values.logic.PlusMinusType;
import ru.mousecray.mousecore.api.utils.MouseCollections;
import ru.mousecray.mousecore.core.config.build.par.AbstractConfigChildBuilderImpl;
import ru.mousecray.mousecore.core.config.par.ConfigParDisablerImpl;
import ru.mousecray.mousecore.core.config.utils.PredefinedValueImpl;
import ru.mousecray.mousecore.core.config.val.logic.ConfigValDisablerImpl;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import java.util.ArrayList;
import java.util.Map;
import java.util.Objects;

@MethodReturnsNonnullByDefault
@ParametersAreNonnullByDefault
public final class ConfigDisablerBuilderImpl<BUILDER extends AbstractConfigChildBuilder> implements ConfigDisablerBuilder<BUILDER> {
    private final     BUILDER                                   childBuilder;
    @Nonnull private  DisplayName                               name;
    private final     boolean                                   useDefaultName;
    private @Nullable ArrayList<Constraint>                     constraints;
    @Nullable private ArrayList<PredefinedValue<PlusMinusType>> configureValues;
    private           boolean                                   disableAdditionalThreshold;
    private           PlusMinusType                             defaultValue  = PlusMinusType.FALSE;
    private           PlusMinusType                             disabledValue = PlusMinusType.TRUE;
    @Nullable private ConfigParDisablerImpl                     builtPar;

    private ConfigDisablerBuilderImpl(BUILDER childBuilder, DisplayName name, boolean useDefaultName) {
        this.childBuilder = childBuilder;
        this.name = name;
        this.useDefaultName = useDefaultName;
    }

    public static <T extends AbstractConfigChildBuilder> ConfigDisablerBuilderImpl<T> create(T sectionBuilder, DisplayName name, boolean useDefaultName) {
        return new ConfigDisablerBuilderImpl<>(
                Objects.requireNonNull(sectionBuilder),
                Objects.requireNonNull(name),
                useDefaultName
        );
    }

    public static <T extends AbstractConfigChildBuilder> ConfigDisablerBuilderImpl<T> create(T sectionBuilder, String displayName, boolean useDefaultName) {
        return create(sectionBuilder, new DisplayName("disabler", Objects.requireNonNull(displayName)), useDefaultName);
    }

    public static <T extends AbstractConfigChildBuilder> ConfigDisablerBuilderImpl<T> createKey(T sectionBuilder, String translationKey) {
        Objects.requireNonNull(sectionBuilder);
        Objects.requireNonNull(translationKey);
        ConfigDisablerBuilderImpl<T> builder = create(sectionBuilder, new DisplayName("disabler", translationKey), false);
        ((AbstractConfigChildBuilderImpl) sectionBuilder).configBuilder.requestTranslation(translationKey, trans -> {
            if (!trans.isEmpty()) {
                builder.updateNameLocalizations(trans);
            }
        });
        return builder;
    }

    private void updateNameLocalizations(Map<ConfigLang, String> translations) {
        name = name.withLocalizations(translations);
        if (builtPar != null) {
            builtPar.setLocalizedDisplayNames(translations);
        }
    }

    @Override public ConfigDisablerBuilderImpl<BUILDER> setDefaultValue(PlusMinusType defaultValue) {
        Objects.requireNonNull(defaultValue);
        this.defaultValue = defaultValue;
        return this;
    }

    @Override public ConfigDisablerBuilderImpl<BUILDER> setDisabledValue(PlusMinusType disabledValue) {
        Objects.requireNonNull(disabledValue);
        this.disabledValue = disabledValue;
        return this;
    }

    @Override public ConfigDisablerBuilderImpl<BUILDER> disableDictionaryThreshold() {
        disableAdditionalThreshold = true;
        return this;
    }

    @Override public ConfigDisablerBuilderImpl<BUILDER> addConfigureValue(DisplayName name, PlusMinusType value) {
        Objects.requireNonNull(name);
        Objects.requireNonNull(value);
        if (configureValues == null) configureValues = new ArrayList<>();
        configureValues.add(new PredefinedValueImpl<>(name, value));
        return this;
    }

    @Override public ConfigDisablerBuilderImpl<BUILDER> addConfigureValue(String internalName, String displayName, PlusMinusType value) {
        return addConfigureValue(new DisplayName(internalName, displayName), value);
    }

    @Override public ConfigDisablerBuilderImpl<BUILDER> addConfigureValueKey(String internalName, String translationKey, PlusMinusType value) {
        Objects.requireNonNull(internalName);
        Objects.requireNonNull(translationKey);
        Objects.requireNonNull(value);

        PredefinedValueImpl<PlusMinusType> pv = new PredefinedValueImpl<>(new DisplayName(internalName, translationKey), value);
        if (configureValues == null) configureValues = new ArrayList<>();
        configureValues.add(pv);

        ((AbstractConfigChildBuilderImpl) childBuilder).configBuilder.requestTranslation(translationKey, translations -> {
            if (!translations.isEmpty()) {
                pv.updateName(current -> current.withLocalizations(translations));
            }
        });
        return this;
    }

    @Override public ConfigDisablerBuilderImpl<BUILDER> addConfigureValueKey(String translationKey, PlusMinusType value) {
        return addConfigureValueKey(translationKey, translationKey, value);
    }

    @Override public ConfigDisablerBuilderImpl<BUILDER> addConstraint(Constraint value) {
        Objects.requireNonNull(value);
        if (constraints == null) constraints = new ArrayList<>();
        constraints.add(value);
        return this;
    }

    @SuppressWarnings("DataFlowIssue") @Override public BUILDER buildDisabler() {
        AbstractConfigChildBuilderImpl cbi = (AbstractConfigChildBuilderImpl) childBuilder;
        ConfigParDisablerImpl par = new ConfigParDisablerImpl(
                name, useDefaultName,
                new ConfigValDisablerImpl(
                        defaultValue, disabledValue,
                        !disableAdditionalThreshold,
                        disableAdditionalThreshold ? null :
                                cbi.hasDictionary()
                                        ? cbi.getDictionary().getLocalizedDefThresholdForType(ValType.PLUS_MINUS) : null,
                        MouseCollections.toArray(constraints, Constraint.class),
                        MouseCollections.toArray(configureValues, PredefinedValue.class)
                ), null);
        builtPar = par;
        cbi.addDisabler(par);
        return childBuilder;
    }
}