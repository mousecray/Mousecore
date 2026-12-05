/*
 * ******************************************************************************
 *  * Copyright © 2026 mousecray
 *  * Licensed under the GNU Lesser General Public License, Version 3.0
 *  *****************************************************************************
 */

package ru.mousecray.mousecore.core.config.build.par.group;

import org.apache.commons.lang3.tuple.Pair;
import ru.mousecray.mousecore.api.DisplayName;
import ru.mousecray.mousecore.api.anno.MethodReturnsNonnullByDefault;
import ru.mousecray.mousecore.api.config.build.par.group.ConfigBranchGroupBuilder;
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
import ru.mousecray.mousecore.core.config.par.group.ConfigParGroupBranchImpl;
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
public final class ConfigBranchGroupBuilderImpl<VAL extends CustomType<?>, TARGET extends CustomType<?>>
        implements ConfigBranchGroupBuilder<VAL, TARGET> {

    private final ConfigParameterGroupBuilderImpl<VAL> parentGroupBuilder;
    private final IValType                             targetValType;
    private final Class<TARGET>                        targetClass;
    private final Function<String, TARGET>             targetCreator;

    private           Pair<DisplayName, ConfigValImpl<VAL>>              matchPar;
    private           Pair<DisplayName, ConfigValImpl<VAL>>              elsePar;
    private           Pair<DisplayName, ConfigValSimpleListImpl<TARGET>> listPar;
    @Nullable private DisplayName                                        listName;
    @Nullable private DisplayName                                        conditionName;

    @Nullable private ConfigLocaleType matchLocaleType;
    @Nullable private ConfigLocaleType elseLocaleType;
    @Nullable private ConfigLocaleType conditionLocaleType;
    @Nullable private ConfigLocaleType listLocaleType;

    @Nullable private ConfigParGroupBranchImpl<VAL, TARGET> builtGroup;

    public ConfigBranchGroupBuilderImpl(
            ConfigParameterGroupBuilderImpl<VAL> parentGroupBuilder,
            IValType targetValType,
            Class<TARGET> targetClass,
            @Nullable Function<String, TARGET> targetCreator
    ) {
        this.parentGroupBuilder = Objects.requireNonNull(parentGroupBuilder);
        this.targetValType = Objects.requireNonNull(targetValType);
        this.targetClass = Objects.requireNonNull(targetClass);
        this.targetCreator = targetCreator != null ? targetCreator : str -> CustomType.parse(targetClass, str);
    }

    public Class<TARGET> getTargetClass()              { return targetClass; }
    public Function<String, TARGET> getTargetCreator() { return targetCreator; }

    @Override public ConfigBranchGroupBuilderImpl<VAL, TARGET> setValues(
            DisplayName matchName, ConfigVal<VAL> matchVal,
            DisplayName elseName, ConfigVal<VAL> elseVal
    ) {
        matchPar = Pair.of(Objects.requireNonNull(matchName), (ConfigValImpl<VAL>) Objects.requireNonNull(matchVal));
        elsePar = Pair.of(Objects.requireNonNull(elseName), (ConfigValImpl<VAL>) Objects.requireNonNull(elseVal));
        matchLocaleType = null;
        elseLocaleType = null;
        return this;
    }

    @Override public ConfigBranchGroupBuilderImpl<VAL, TARGET> setValues(
            String matchDisplayName, ConfigVal<VAL> matchVal,
            String elseDisplayName, ConfigVal<VAL> elseVal
    ) {
        return setValues(
                new DisplayName("internal$match", matchDisplayName), matchVal,
                new DisplayName("internal$else", elseDisplayName), elseVal
        );
    }

    @Override public ConfigBranchGroupBuilderImpl<VAL, TARGET> setValuesKey(
            String matchTranslationKey, ConfigVal<VAL> matchVal,
            String elseTranslationKey, ConfigVal<VAL> elseVal
    ) {
        DisplayName matchName = new DisplayName("internal$match", matchTranslationKey);
        DisplayName elseName  = new DisplayName("internal$else", elseTranslationKey);

        setValues(matchName, matchVal, elseName, elseVal);

        parentGroupBuilder.configBuilder.requestTranslation(matchTranslationKey, trans -> {
            if (!trans.isEmpty()) {
                if (matchPar != null) matchPar = Pair.of(matchPar.getKey().withLocalizations(trans), matchPar.getValue());
                if (builtGroup != null) builtGroup.updateMatchLocalizations(trans);
            }
        });
        parentGroupBuilder.configBuilder.requestTranslation(elseTranslationKey, trans -> {
            if (!trans.isEmpty()) {
                if (elsePar != null) elsePar = Pair.of(elsePar.getKey().withLocalizations(trans), elsePar.getValue());
                if (builtGroup != null) builtGroup.updateElseLocalizations(trans);
            }
        });

        return this;
    }

    @Override public ConfigBranchGroupBuilderImpl<VAL, TARGET> setValues(ConfigVal<VAL> matchVal, ConfigVal<VAL> elseVal) {
        setValues(
                createLocalizedSlotName("internal$match", ConfigLocaleType.GROUP_MATCH_VALUE), matchVal,
                createLocalizedSlotName("internal$else", ConfigLocaleType.GROUP_ELSE_VALUE), elseVal
        );
        matchLocaleType = ConfigLocaleType.GROUP_MATCH_VALUE;
        elseLocaleType = ConfigLocaleType.GROUP_ELSE_VALUE;
        return this;
    }

    @Override public ConfigBranchGroupBuilderImpl<VAL, TARGET> configureCondition(DisplayName name) {
        conditionName = Objects.requireNonNull(name);
        conditionLocaleType = null;
        return this;
    }

    @Override public ConfigBranchGroupBuilderImpl<VAL, TARGET> configureCondition(String displayName) {
        return configureCondition(new DisplayName("internal$condition", displayName));
    }

    @Override public ConfigBranchGroupBuilderImpl<VAL, TARGET> configureConditionKey(String translationKey) {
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
    public <O extends OtherType<?>> ConfigOtherListBuilderImpl<O, ConfigBranchGroupBuilder<VAL, TARGET>> configureTargetList(DisplayName name) {
        listName = Objects.requireNonNull(name);
        listLocaleType = null;
        return ConfigOtherListBuilderImpl.create(
                this, targetValType, (Function<String, O>) targetCreator,
                listVal -> listPar = Pair.of(listName, (ConfigValSimpleListImpl<TARGET>) listVal)
        );
    }

    @Override public <O extends OtherType<?>> ConfigOtherListBuilderImpl<O, ConfigBranchGroupBuilder<VAL, TARGET>> configureTargetList(String displayName) {
        return configureTargetList(new DisplayName("internal$list", displayName));
    }

    @Override
    public <O extends OtherType<?>> ConfigOtherListBuilderImpl<O, ConfigBranchGroupBuilder<VAL, TARGET>> configureTargetListKey(String translationKey) {
        DisplayName                                                          name    = new DisplayName("internal$list", translationKey);
        ConfigOtherListBuilderImpl<O, ConfigBranchGroupBuilder<VAL, TARGET>> builder = configureTargetList(name);
        parentGroupBuilder.configBuilder.requestTranslation(translationKey, trans -> {
            if (!trans.isEmpty()) {
                if (listName != null) listName = listName.withLocalizations(trans);
                if (listPar != null) listPar = Pair.of(listPar.getKey().withLocalizations(trans), listPar.getValue());
                if (builtGroup != null) builtGroup.updateListLocalizations(trans);
            }
        });
        return builder;
    }

    @Override public <O extends OtherType<?>> ConfigOtherListBuilderImpl<O, ConfigBranchGroupBuilder<VAL, TARGET>> configureTargetList() {
        ConfigOtherListBuilderImpl<O, ConfigBranchGroupBuilder<VAL, TARGET>> builder =
                configureTargetList(createLocalizedSlotName("internal$list", ConfigLocaleType.GROUP_FILTER_LIST));
        listLocaleType = ConfigLocaleType.GROUP_FILTER_LIST;
        return builder;
    }

    @SuppressWarnings("unchecked") @Override public ConfigListBuilderImpl<ConfigBranchGroupBuilder<VAL, TARGET>> configureCustomList(DisplayName name) {
        listName = Objects.requireNonNull(name);
        listLocaleType = null;
        return ConfigListBuilderImpl.create(this, listVal -> {
            listPar = Pair.of(listName, (ConfigValSimpleListImpl<TARGET>) listVal);
        });
    }

    @Override public ConfigListBuilderImpl<ConfigBranchGroupBuilder<VAL, TARGET>> configureCustomList(String displayName) {
        return configureCustomList(new DisplayName("internal$list", displayName));
    }

    @Override public ConfigListBuilderImpl<ConfigBranchGroupBuilder<VAL, TARGET>> configureCustomList() {
        ConfigListBuilderImpl<ConfigBranchGroupBuilder<VAL, TARGET>> builder =
                configureCustomList(createLocalizedSlotName("internal$list", ConfigLocaleType.GROUP_FILTER_LIST));
        listLocaleType = ConfigLocaleType.GROUP_FILTER_LIST;
        return builder;
    }

    @Override public ConfigListBuilderImpl<ConfigBranchGroupBuilder<VAL, TARGET>> configureCustomListKey(String translationKey) {
        DisplayName                                                  name    = new DisplayName("internal$list", translationKey);
        ConfigListBuilderImpl<ConfigBranchGroupBuilder<VAL, TARGET>> builder = configureCustomList(name);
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

    @SuppressWarnings("DataFlowIssue") @Override public ConfigParameterGroupBuilderImpl<VAL> buildBranchGroup() {
        if (matchPar == null || elsePar == null) throw new IllegalStateException("Branch group requires both match and else values");

        String anyStr  = resolveLocale(ConfigLocaleType.ANY_VARIANT);
        String noneStr = resolveLocale(ConfigLocaleType.NONE_VARIANT);
        String listStr = resolveLocale(ConfigLocaleType.LIST_VARIANT);

        ConfigLocaleType condLocale = conditionName == null ? ConfigLocaleType.GROUP_RULE : conditionLocaleType;
        DisplayName condDisplayName = conditionName != null ? conditionName
                : createLocalizedSlotName("internal$condition", ConfigLocaleType.GROUP_RULE);

        ConfigValConditionImpl<TARGET> condVal = new ConfigValConditionImpl<>(
                targetValType, null, true, true, true,
                ConditionType.ANY(anyStr),
                ConditionType.NONE(noneStr),
                listPar != null ? listPar.getRight()::getValue : null,
                anyStr, noneStr, listStr,
                hasDictionary() ? getDictionary().getLocalizedDefThresholdForType(ValType.SIMPLE_CONDITION) : null,
                hasDictionary() ? getDictionary().getLocalizedDefUseListForType(ValType.SIMPLE_CONDITION) : null,
                null
        );

        ConfigParGroupBranchImpl<VAL, TARGET> group = new ConfigParGroupBranchImpl<>(
                parentGroupBuilder.name, parentGroupBuilder.getDisabler(),
                matchPar, matchLocaleType,
                elsePar, elseLocaleType,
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