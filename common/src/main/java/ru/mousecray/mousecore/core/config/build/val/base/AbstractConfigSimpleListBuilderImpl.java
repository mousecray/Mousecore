package ru.mousecray.mousecore.core.config.build.val.base;

import ru.mousecray.mousecore.api.DisplayName;
import ru.mousecray.mousecore.api.config.build.IConfigListOwnerBuilder;
import ru.mousecray.mousecore.api.config.build.val.base.AbstractConfigSimpleListBuilder;
import ru.mousecray.mousecore.api.config.utils.Constraint;
import ru.mousecray.mousecore.api.config.utils.PredefinedValue;
import ru.mousecray.mousecore.api.config.val.base.ConfigValSimpleList;
import ru.mousecray.mousecore.api.customtype.CustomType;
import ru.mousecray.mousecore.api.customtype.type.IValType;
import ru.mousecray.mousecore.api.customtype.values.collection.SimpleListType;
import ru.mousecray.mousecore.api.customtype.values.logic.ConditionalValType;
import ru.mousecray.mousecore.api.utils.MouseCollections;
import ru.mousecray.mousecore.core.config.build.MouseConfigBuilderImpl;
import ru.mousecray.mousecore.core.config.build.par.AbstractConfigChildBuilderImpl;
import ru.mousecray.mousecore.core.config.build.par.group.ConfigBranchGroupBuilderImpl;
import ru.mousecray.mousecore.core.config.build.par.group.ConfigConditionalGroupBuilderImpl;
import ru.mousecray.mousecore.core.config.build.par.group.ConfigTransformerGroupBuilderImpl;
import ru.mousecray.mousecore.core.config.build.val.ConfigCollectionContainerBuilderImpl;
import ru.mousecray.mousecore.core.config.utils.PredefinedValueImpl;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Function;

public abstract class AbstractConfigSimpleListBuilderImpl<
        BUILDER extends IConfigListOwnerBuilder,
        LIST_COMPONENT_TYPE extends CustomType<?>,
        SELF extends AbstractConfigSimpleListBuilder<BUILDER, LIST_COMPONENT_TYPE, SELF>
        > implements AbstractConfigSimpleListBuilder<BUILDER, LIST_COMPONENT_TYPE, SELF> {
    protected final BUILDER                          parBuilder;
    protected final Consumer<ConfigValSimpleList<?>> onComplete;

    @Nullable protected List<ConditionalValType<LIST_COMPONENT_TYPE>> rawDefaultEntries;
    @Nullable protected List<ConditionalValType<LIST_COMPONENT_TYPE>> rawDisabledEntries;

    @Nullable protected ArrayList<Constraint<? extends CustomType<?>>>                  constraints;
    @Nullable protected ArrayList<PredefinedValue<SimpleListType<LIST_COMPONENT_TYPE>>> configureValues;
    protected           boolean                                                         conditional;
    protected           boolean                                                         unique;

    protected AbstractConfigSimpleListBuilderImpl(BUILDER parBuilder, Consumer<ConfigValSimpleList<?>> onComplete) {
        this.parBuilder = parBuilder;
        this.onComplete = onComplete;
    }

    public abstract IValType getComponentValType();
    @Nullable public Function<String, LIST_COMPONENT_TYPE> getValCreator() { return null; }

    public boolean isConditional()                                         { return conditional; }

    @Override public ConfigCollectionContainerBuilderImpl<BUILDER, LIST_COMPONENT_TYPE, SELF> createDefaultValues() {
        return ConfigCollectionContainerBuilderImpl.create(self(), entries -> rawDefaultEntries = entries);
    }

    @Override public ConfigCollectionContainerBuilderImpl<BUILDER, LIST_COMPONENT_TYPE, SELF> createDisabledValues() {
        return ConfigCollectionContainerBuilderImpl.create(self(), entries -> rawDisabledEntries = entries);
    }

    @Override public SELF addConfigureValue(DisplayName name, SimpleListType<LIST_COMPONENT_TYPE> value) {
        Objects.requireNonNull(name);
        Objects.requireNonNull(value);
        if (configureValues == null) configureValues = new ArrayList<>();
        configureValues.add(new PredefinedValueImpl<>(name, value));
        return self();
    }

    @Override public SELF addConfigureValue(String internalName, String displayName, SimpleListType<LIST_COMPONENT_TYPE> value) {
        return addConfigureValue(new DisplayName(internalName, displayName), value);
    }

    @Override public SELF addConfigureValueKey(String internalName, String translationKey, SimpleListType<LIST_COMPONENT_TYPE> value) {
        Objects.requireNonNull(internalName);
        Objects.requireNonNull(translationKey);
        Objects.requireNonNull(value);

        PredefinedValueImpl<SimpleListType<LIST_COMPONENT_TYPE>> pv =
                new PredefinedValueImpl<>(new DisplayName(internalName, translationKey), value);
        if (configureValues == null) configureValues = new ArrayList<>();
        configureValues.add(pv);

        MouseConfigBuilderImpl rootBuilder = resolveConfigBuilder();
        if (rootBuilder != null) {
            rootBuilder.requestTranslation(translationKey, translations -> {
                if (!translations.isEmpty()) {
                    pv.updateName(current -> current.withLocalizations(translations));
                }
            });
        }
        return self();
    }

    @Nullable
    private MouseConfigBuilderImpl resolveConfigBuilder() {
        if (parBuilder instanceof AbstractConfigChildBuilderImpl cbi) return cbi.configBuilder;
        if (parBuilder instanceof ConfigBranchGroupBuilderImpl<?, ?> bg) return bg.getConfigBuilder();
        if (parBuilder instanceof ConfigConditionalGroupBuilderImpl<?, ?> cg) return cg.getConfigBuilder();
        if (parBuilder instanceof ConfigTransformerGroupBuilderImpl<?, ?> tg) return tg.getConfigBuilder();
        return null;
    }

    @Override public SELF addConfigureValueKey(String translationKey, SimpleListType<LIST_COMPONENT_TYPE> value) {
        return addConfigureValueKey(translationKey, translationKey, value);
    }

    @Override public SELF addConstraint(Constraint<?> value) {
        Objects.requireNonNull(value);
        if (constraints == null) constraints = new ArrayList<>();
        constraints.add(value);
        return self();
    }

    @Override public SELF setConditional() {
        conditional = true;
        return self();
    }

    @Override public SELF setUnique() {
        unique = true;
        return self();
    }

    @Nullable
    protected SimpleListType<LIST_COMPONENT_TYPE> resolveValue(@Nullable List<ConditionalValType<LIST_COMPONENT_TYPE>> entries, String valueName) {
        if (entries == null) return null;
        validateEntries(entries, valueName);
        return SimpleListType.createWithEntries(getComponentValType(), conditional, unique, getValCreator(), entries);
    }

    protected void validateEntries(List<ConditionalValType<LIST_COMPONENT_TYPE>> entries, String valueName) { }
    @Nullable
    protected Constraint<? extends CustomType<?>>[] genConstraints() { return MouseCollections.toArray(constraints, Constraint.class); }

    @Nullable
    protected PredefinedValue<SimpleListType<LIST_COMPONENT_TYPE>>[] genConfigure() { return MouseCollections.toArray(configureValues, PredefinedValue.class); }

    @SuppressWarnings("unchecked") protected SELF self() { return (SELF) this; }
}