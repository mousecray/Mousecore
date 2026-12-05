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
import ru.mousecray.mousecore.api.config.build.par.group.ConfigTransformerGroupBuilder;
import ru.mousecray.mousecore.api.config.utils.ConfigDictionary;
import ru.mousecray.mousecore.api.config.utils.ConfigLang;
import ru.mousecray.mousecore.api.config.utils.ConfigLocaleType;
import ru.mousecray.mousecore.api.config.val.ConfigVal;
import ru.mousecray.mousecore.api.customtype.CustomType;
import ru.mousecray.mousecore.api.customtype.OtherType;
import ru.mousecray.mousecore.api.customtype.type.IValType;
import ru.mousecray.mousecore.api.customtype.type.ValType;
import ru.mousecray.mousecore.api.customtype.values.logic.ConditionType;
import ru.mousecray.mousecore.core.config.build.MouseConfigBuilderImpl;
import ru.mousecray.mousecore.core.config.build.val.ConfigListBuilderImpl;
import ru.mousecray.mousecore.core.config.build.val.list.ConfigOtherListBuilderImpl;
import ru.mousecray.mousecore.core.config.par.group.ConfigParGroupTransformerImpl;
import ru.mousecray.mousecore.core.config.val.ConfigValImpl;
import ru.mousecray.mousecore.core.config.val.base.ConfigValSimpleListImpl;
import ru.mousecray.mousecore.core.config.val.logic.ConfigValConditionImpl;

import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;

@MethodReturnsNonnullByDefault
@ParametersAreNonnullByDefault
public final class ConfigTransformerGroupBuilderImpl<T extends CustomType<?>, CONTEXT extends CustomType<?>>
        implements ConfigTransformerGroupBuilder<T, CONTEXT> {

    private final ConfigParameterGroupBuilderImpl<T> parentGroupBuilder;
    private final IValType                           contextValType;
    private final Class<CONTEXT>                     contextClass;
    private final Function<String, CONTEXT>          contextCreator;

    private           Pair<DisplayName, ConfigValImpl<T>>                 replacementPar;
    private           Pair<DisplayName, ConfigValSimpleListImpl<CONTEXT>> listPar;
    @Nullable private DisplayName                                         listName;
    @Nullable private DisplayName                                         conditionName;

    @Nullable private ConfigLocaleType replacementLocaleType;
    @Nullable private ConfigLocaleType conditionLocaleType;
    @Nullable private ConfigLocaleType listLocaleType;

    @Nullable private ConfigParGroupTransformerImpl<T, CONTEXT> builtGroup;

    public ConfigTransformerGroupBuilderImpl(
            ConfigParameterGroupBuilderImpl<T> parentGroupBuilder,
            IValType contextValType,
            Class<CONTEXT> contextClass,
            @Nullable Function<String, CONTEXT> contextCreator
    ) {
        this.parentGroupBuilder = Objects.requireNonNull(parentGroupBuilder);
        this.contextValType = Objects.requireNonNull(contextValType);
        this.contextClass = Objects.requireNonNull(contextClass);
        this.contextCreator = contextCreator != null ? contextCreator : str -> CustomType.parse(contextClass, str);
    }

    public Class<CONTEXT> getContextClass()              { return contextClass; }
    public Function<String, CONTEXT> getContextCreator() { return contextCreator; }

    @Override public ConfigTransformerGroupBuilderImpl<T, CONTEXT> setReplacement(DisplayName name, ConfigVal<T> replacementVal) {
        replacementPar = Pair.of(Objects.requireNonNull(name), (ConfigValImpl<T>) Objects.requireNonNull(replacementVal));
        replacementLocaleType = null;
        return this;
    }

    @Override public ConfigTransformerGroupBuilderImpl<T, CONTEXT> setReplacement(String displayName, ConfigVal<T> replacementVal) {
        return setReplacement(new DisplayName("internal$replacement", displayName), replacementVal);
    }

    @Override public ConfigTransformerGroupBuilderImpl<T, CONTEXT> setReplacementKey(String translationKey, ConfigVal<T> replacementVal) {
        DisplayName name = new DisplayName("internal$replacement", translationKey);
        setReplacement(name, replacementVal);
        parentGroupBuilder.configBuilder.requestTranslation(translationKey, trans -> {
            if (!trans.isEmpty()) {
                if (replacementPar != null) replacementPar = Pair.of(replacementPar.getKey().withLocalizations(trans), replacementPar.getValue());
                if (builtGroup != null) builtGroup.updateReplacementLocalizations(trans);
            }
        });
        return this;
    }

    @Override public ConfigTransformerGroupBuilderImpl<T, CONTEXT> setReplacement(ConfigVal<T> replacementVal) {
        setReplacement(createLocalizedSlotName("internal$replacement", ConfigLocaleType.GROUP_REPLACEMENT), replacementVal);
        replacementLocaleType = ConfigLocaleType.GROUP_REPLACEMENT;
        return this;
    }

    @Override public ConfigTransformerGroupBuilderImpl<T, CONTEXT> configureCondition(DisplayName name) {
        conditionName = Objects.requireNonNull(name);
        conditionLocaleType = null;
        return this;
    }

    @Override public ConfigTransformerGroupBuilderImpl<T, CONTEXT> configureCondition(String displayName) {
        return configureCondition(new DisplayName("internal$condition", displayName));
    }

    @Override public ConfigTransformerGroupBuilderImpl<T, CONTEXT> configureConditionKey(String translationKey) {
        DisplayName name = new DisplayName("internal$condition", translationKey);
        configureCondition(name);
        parentGroupBuilder.configBuilder.requestTranslation(translationKey, trans -> {
            if (!trans.isEmpty()) {
                if (conditionName != null) conditionName = conditionName.withLocalizations(trans);
                if (builtGroup != null) builtGroup.updateConditionLocalizations(trans);
            }
        });
        return this;
    }

    @SuppressWarnings("unchecked") @Override
    public <O extends OtherType<?>> ConfigOtherListBuilderImpl<O, ConfigTransformerGroupBuilder<T, CONTEXT>> configureTargetList(DisplayName name) {
        listName = Objects.requireNonNull(name);
        listLocaleType = null;
        return ConfigOtherListBuilderImpl.create(this, contextValType, (Function<String, O>) contextCreator, listVal -> {
            listPar = Pair.of(listName, (ConfigValSimpleListImpl<CONTEXT>) listVal);
        });
    }

    @Override
    public <O extends OtherType<?>> ConfigOtherListBuilderImpl<O, ConfigTransformerGroupBuilder<T, CONTEXT>> configureTargetList(String displayName) {
        return configureTargetList(new DisplayName("internal$list", displayName));
    }

    @Override
    public <O extends OtherType<?>> ConfigOtherListBuilderImpl<O, ConfigTransformerGroupBuilder<T, CONTEXT>> configureTargetListKey(String translationKey) {
        DisplayName                                                              name    = new DisplayName("internal$list", translationKey);
        ConfigOtherListBuilderImpl<O, ConfigTransformerGroupBuilder<T, CONTEXT>> builder = configureTargetList(name);
        parentGroupBuilder.configBuilder.requestTranslation(translationKey, trans -> {
            if (!trans.isEmpty()) {
                if (listName != null) listName = listName.withLocalizations(trans);
                if (listPar != null) listPar = Pair.of(listPar.getKey().withLocalizations(trans), listPar.getValue());
                if (builtGroup != null) builtGroup.updateListLocalizations(trans);
            }
        });
        return builder;
    }

    @Override public <O extends OtherType<?>> ConfigOtherListBuilderImpl<O, ConfigTransformerGroupBuilder<T, CONTEXT>> configureTargetList() {
        ConfigOtherListBuilderImpl<O, ConfigTransformerGroupBuilder<T, CONTEXT>> builder =
                configureTargetList(createLocalizedSlotName("internal$list", ConfigLocaleType.GROUP_FILTER_LIST));
        listLocaleType = ConfigLocaleType.GROUP_FILTER_LIST;
        return builder;
    }

    @SuppressWarnings("unchecked") @Override public ConfigListBuilderImpl<ConfigTransformerGroupBuilder<T, CONTEXT>> configureCustomList(DisplayName name) {
        listName = Objects.requireNonNull(name);
        listLocaleType = null;
        return ConfigListBuilderImpl.create(this, listVal -> {
            listPar = Pair.of(listName, (ConfigValSimpleListImpl<CONTEXT>) listVal);
        });
    }

    @Override public ConfigListBuilderImpl<ConfigTransformerGroupBuilder<T, CONTEXT>> configureCustomList(String displayName) {
        return configureCustomList(new DisplayName("internal$list", displayName));
    }

    @Override public ConfigListBuilderImpl<ConfigTransformerGroupBuilder<T, CONTEXT>> configureCustomList() {
        ConfigListBuilderImpl<ConfigTransformerGroupBuilder<T, CONTEXT>> builder =
                configureCustomList(createLocalizedSlotName("internal$list", ConfigLocaleType.GROUP_FILTER_LIST));
        listLocaleType = ConfigLocaleType.GROUP_FILTER_LIST;
        return builder;
    }

    @Override public ConfigListBuilderImpl<ConfigTransformerGroupBuilder<T, CONTEXT>> configureCustomListKey(String translationKey) {
        DisplayName                                                      name    = new DisplayName("internal$list", translationKey);
        ConfigListBuilderImpl<ConfigTransformerGroupBuilder<T, CONTEXT>> builder = configureCustomList(name);
        parentGroupBuilder.configBuilder.requestTranslation(translationKey, trans -> {
            if (!trans.isEmpty()) {
                if (listName != null) listName = listName.withLocalizations(trans);
                if (listPar != null) listPar = Pair.of(listPar.getKey().withLocalizations(trans), listPar.getValue());
                if (builtGroup != null) builtGroup.updateListLocalizations(trans);
            }
        });
        return builder;
    }

    @SuppressWarnings("DataFlowIssue")
    private DisplayName createLocalizedSlotName(String internalName, ConfigLocaleType localeType) {
        Map<ConfigLang, String> allLocales = hasDictionary()
                ? getDictionary().getAllLocalesForLocale(localeType)
                : Collections.emptyMap();
        String def = hasDictionary() ? getDictionary().getLocaleForLocale(localeType) : localeType.getDisplayName();
        return new DisplayName(internalName, def, allLocales);
    }

    @SuppressWarnings("DataFlowIssue")
    private String resolveLocale(ConfigLocaleType localeType) {
        return hasDictionary() ? getDictionary().getLocaleForLocale(localeType) : localeType.getDisplayName();
    }

    @SuppressWarnings("DataFlowIssue") @Override public ConfigParameterGroupBuilderImpl<T> buildTransformerGroup() {
        if (replacementPar == null) throw new IllegalStateException("Transformer group requires replacement value");

        String anyStr  = resolveLocale(ConfigLocaleType.ANY_VARIANT);
        String noneStr = resolveLocale(ConfigLocaleType.NONE_VARIANT);
        String listStr = resolveLocale(ConfigLocaleType.LIST_VARIANT);

        ConfigLocaleType condLocale = conditionName == null ? ConfigLocaleType.GROUP_RULE : conditionLocaleType;
        DisplayName condDisplayName = conditionName != null ? conditionName
                : createLocalizedSlotName("internal$condition", ConfigLocaleType.GROUP_RULE);

        ConfigValConditionImpl<CONTEXT> condVal = new ConfigValConditionImpl<>(
                contextValType, null, true, true, true,
                ConditionType.ANY(anyStr),
                ConditionType.NONE(noneStr),
                listPar != null ? listPar.getRight()::getValue : null,
                anyStr, noneStr, listStr,
                hasDictionary() ? getDictionary().getLocalizedDefThresholdForType(ValType.SIMPLE_CONDITION) : null,
                hasDictionary() ? getDictionary().getLocalizedDefUseListForType(ValType.SIMPLE_CONDITION) : null,
                null
        );

        ConfigParGroupTransformerImpl<T, CONTEXT> group = new ConfigParGroupTransformerImpl<>(
                parentGroupBuilder.name, parentGroupBuilder.getDisabler(),
                replacementPar, replacementLocaleType,
                parentGroupBuilder.getComment(),
                Pair.of(condDisplayName, condVal), condLocale,
                listPar, listPar != null ? listLocaleType : null
        );
        builtGroup = group;
        parentGroupBuilder.setGroup(group);
        return parentGroupBuilder;
    }

    public MouseConfigBuilderImpl getConfigBuilder()   { return parentGroupBuilder.configBuilder; }
    private boolean hasDictionary()                    { return parentGroupBuilder.hasDictionary(); }
    @Nullable private ConfigDictionary getDictionary() { return parentGroupBuilder.getDictionary(); }
}