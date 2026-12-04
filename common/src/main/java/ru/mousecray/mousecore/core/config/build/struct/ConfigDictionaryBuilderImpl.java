/*******************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 ******************************************************************************/

package ru.mousecray.mousecore.core.config.build.struct;

import com.google.common.collect.ImmutableList;
import org.apache.commons.lang3.tuple.Pair;
import org.apache.commons.lang3.tuple.Triple;
import ru.mousecray.mousecore.api.DisplayName;
import ru.mousecray.mousecore.api.anno.MethodReturnsNonnullByDefault;
import ru.mousecray.mousecore.api.config.utils.ConfigLang;
import ru.mousecray.mousecore.api.config.utils.ConfigLocaleType;
import ru.mousecray.mousecore.api.config.val.ILocaleType;
import ru.mousecray.mousecore.api.customtype.type.IValType;
import ru.mousecray.mousecore.api.customtype.type.ValType;
import ru.mousecray.mousecore.api.log.ConsoleColor;
import ru.mousecray.mousecore.api.log.LogPrefixes;
import ru.mousecray.mousecore.api.platform.PlatformHelper;
import ru.mousecray.mousecore.api.utils.MouseCollections;
import ru.mousecray.mousecore.api.utils.MouseStrings;
import ru.mousecray.mousecore.core.config.build.MouseConfigBuilderImpl;
import ru.mousecray.mousecore.core.config.utils.ConfigDictionaryImpl;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import java.util.*;

@MethodReturnsNonnullByDefault
@ParametersAreNonnullByDefault
public final class ConfigDictionaryBuilderImpl implements ru.mousecray.mousecore.api.config.build.struct.ConfigDictionaryBuilder {
    @Nonnull private final MouseConfigBuilderImpl owner;

    @Nonnull public  ConfigLang workingLang  = ConfigLang.EN_US;
    @Nullable public ConfigLang fallbackLang = null;
    @Nullable public ConfigLang fixedLang    = null;

    private final Map<ConfigLang, Map<ILocaleType, String>>                            localeTypes       = new EnumMap<>(ConfigLang.class);
    private final Map<ConfigLang, Map<IValType, List<Pair<String, String>>>>           defThreshold      = new EnumMap<>(ConfigLang.class);
    private final Map<ConfigLang, Map<IValType, List<String>>>                         defUseList        = new EnumMap<>(ConfigLang.class);
    private final Map<ConfigLang, Map<IValType, List<Triple<String, String, String>>>> defStandard       = new EnumMap<>(ConfigLang.class);
    private final Map<ConfigLang, Map<IValType, String>>                               localizedValTypes = new EnumMap<>(ConfigLang.class);
    private final Map<ConfigLang, Map<IValType, String>>                               rulesValTypes     = new EnumMap<>(ConfigLang.class);

    private ConfigDictionaryBuilderImpl(MouseConfigBuilderImpl owner) {
        this.owner = Objects.requireNonNull(owner);
    }

    public static ConfigDictionaryBuilderImpl create(MouseConfigBuilderImpl owner) {
        return new ConfigDictionaryBuilderImpl(owner);
    }

    public static ConfigDictionaryBuilderImpl create(MouseConfigBuilderImpl owner, ConfigLang defaultWorkingLang) {
        ConfigDictionaryBuilderImpl builder = new ConfigDictionaryBuilderImpl(owner);
        builder.workingLang = Objects.requireNonNull(defaultWorkingLang);
        return builder;
    }

    @Override public ConfigDictionaryBuilderImpl setBaseLanguage(ConfigLang lang) {
        workingLang = Objects.requireNonNull(lang);
        return this;
    }

    @Override public ConfigDictionaryBuilderImpl setFallbackLanguage(ConfigLang lang) {
        fallbackLang = Objects.requireNonNull(lang);
        return this;
    }

    @Override public ConfigDictionaryBuilderImpl setFixedLanguage(ConfigLang lang) {
        fixedLang = Objects.requireNonNull(lang);
        return this;
    }

    @Override public ConfigDictionaryBuilderImpl setDynamicLanguage() {
        fixedLang = null;
        return this;
    }

    @Override public ConfigDictionaryBuilderImpl setDefaults() {
        setDefaults(ConfigLang.EN_US, ConfigLang.RU_RU);
        if (fallbackLang == null) fallbackLang = ConfigLang.EN_US;
        return this;
    }

    @Override public ConfigDictionaryBuilderImpl setDefaults(ConfigLang... langs) {
        ConfigLang[] res = MouseCollections.map(v -> {
            setDefaultForLanguage(v);
            return v;
        }, true, langs);
        if (res == null && owner.logger != null) {
            owner.logger.atWarn()
                    .withPrefix(LogPrefixes.CONFIG)
                    .withStyle(ConsoleColor.YELLOW_BG)
                    .log("MouseConfig {0} got null defaults languages, which will be skipped", owner.getModId());
        }
        return this;
    }

    @Override public ConfigDictionaryBuilderImpl setDefaultForLanguage(ConfigLang language) {
        Objects.requireNonNull(language);
        switch (language) {
            case RU_RU -> {
                setLocaleForLocale(language, ConfigLocaleType.DEFAULT, "По-умолчанию");
                setLocaleForLocale(language, ConfigLocaleType.DISABLED, "Отключённое");
                setLocaleForLocale(language, ConfigLocaleType.PREDEFINED, "Предопределёно");
                setLocaleForLocale(language, ConfigLocaleType.RANGE, "Диапазон");
                setLocaleForLocale(language, ConfigLocaleType.TYPE, "Тип");
                setLocaleForLocale(language, ConfigLocaleType.DISABLE_PAR, "Отключить");
                setLocaleForLocale(language, ConfigLocaleType.DISABLED_STATE, "Отключено");
                setLocaleForLocale(language, ConfigLocaleType.CONSTRAINTS, "Ограничения");
                setLocaleForLocale(language, ConfigLocaleType.VARIANTS, "Варианты");
                setLocaleForLocale(language, ConfigLocaleType.RULES, "Правила");
                setLocaleForLocale(language, ConfigLocaleType.ANY_VARIANT, "Любой");
                setLocaleForLocale(language, ConfigLocaleType.NONE_VARIANT, "Никакой");
                setLocaleForLocale(language, ConfigLocaleType.LIST_VARIANT, "Использовать список");
                setLocaleForLocale(language, ConfigLocaleType.RULE_MODIFIER_CONDITIONAL, "[!] перед значением - противоположное");
                setLocaleForLocale(language, ConfigLocaleType.RULE_MODIFIER_UNIQUE, "Дубликаты запрещены");

                setLocaleForValType(language, ValType.PLUS_MINUS, "Логический");
                setLocaleForValType(language, ValType.DECIMAL, "Дробное число");
                setLocaleForValType(language, ValType.INTEGRAL, "Целое число");
                setLocaleForValType(language, ValType.SIMPLE_STRING, "Строка");
                setLocaleForValType(language, ValType.PERCENT, "Процент");
                setLocaleForValType(language, ValType.UNDEFINED, "Не определено");
                setLocaleForValType(language, ValType.RANDOM_QUANTITY, "Случайное кол-во", "[мин]-[макс]:[шанс]%");
                setLocaleForValType(language, ValType.SIMPLE_CONDITION, "Условие");
                setLocaleForValType(language, ValType.SIMPLE_LIST, "Список", "Разделитель значений - [,]. В начале новой строки - [│] как в секции");

                setLocaleForValType(language, ValType.RANGE, "Диапазон");
                setLocaleForValType(language, ValType.TIME, "Время");
                setLocaleForValType(language, ValType.VECTOR3D, "Вектор 3D");
                setLocaleForValType(language, ValType.BLOCK_POS, "Позиция блока");
                setLocaleForValType(language, ValType.ENUM, "Перечисление");
                setLocaleForValType(language, ValType.COLOR, "Цвет");
                setLocaleForValType(language, ValType.REGEX, "Регулярное выражение");
                setLocaleForValType(language, ValType.EXPRESSION, "Математическое выражение");
                setLocaleForValType(language, ValType.SIMPLE_TUPLE, "Кортеж");
                setLocaleForValType(language, ValType.SIMPLE_MAP, "Карта");
                setLocaleForValType(language, ValType.SIMPLE_TABLE, "Таблица");
                setLocaleForValType(language, ValType.SIMPLE_MATRIX, "Матрица");
                setLocaleForValType(language, ValType.NBT, "NBT");
                setLocaleForValType(language, ValType.MINECRAFT_BLOCK, "Блок Minecraft");
                setLocaleForValType(language, ValType.MINECRAFT_ITEM, "Предмет Minecraft");
                setLocaleForValType(language, ValType.MINECRAFT_ITEM_STACK, "Стак предметов Minecraft");
                setLocaleForValType(language, ValType.MINECRAFT_TAG, "Тег Minecraft");
                setLocaleForValType(language, ValType.MINECRAFT_ENTITY, "Сущность Minecraft");
                setLocaleForValType(language, ValType.MINECRAFT_DIMENSION, "Измерение Minecraft");
                setLocaleForValType(language, ValType.MINECRAFT_BIOME, "Биом Minecraft");
                setLocaleForValType(language, ValType.MINECRAFT_EFFECT, "Эффект Minecraft");
                setLocaleForValType(language, ValType.MINECRAFT_ENCHANTMENT, "Зачарование Minecraft");
                setLocaleForValType(language, ValType.MINECRAFT_PARTICLE, "Частица Minecraft");
                setLocaleForValType(language, ValType.MINECRAFT_SOUND, "Звук Minecraft");

                setLocaleForLocale(language, ConfigLocaleType.GROUP_RULE, "Правило");
                setLocaleForLocale(language, ConfigLocaleType.GROUP_FILTER_LIST, "Список фильтрации");
                setLocaleForLocale(language, ConfigLocaleType.GROUP_VALUE, "Значение");
                setLocaleForLocale(language, ConfigLocaleType.GROUP_RANGE, "Диапазон");
                setLocaleForLocale(language, ConfigLocaleType.GROUP_MATCH_VALUE, "Значение при совпадении");
                setLocaleForLocale(language, ConfigLocaleType.GROUP_ELSE_VALUE, "Значение иначе");
                setLocaleForLocale(language, ConfigLocaleType.GROUP_REPLACEMENT, "Замена");
                setLocaleForLocale(language, ConfigLocaleType.GROUP_FALLBACK, "По-умолчанию");

                setLocaleForLocale(language, ConfigLocaleType.STATE, "Состояние");
                setLocaleForLocale(language, ConfigLocaleType.STATE_FROZEN, "Заморожено");
                setLocaleForLocale(language, ConfigLocaleType.STATE_NEW, "Новое");
                setLocaleForLocale(language, ConfigLocaleType.STATE_DEPRECATED, "Устарело");
                setLocaleForLocale(language, ConfigLocaleType.STATE_UNUSED, "Не используется");
                setLocaleForLocale(language, ConfigLocaleType.STATE_EXPERIMENTAL, "Экспериментально");
                setLocaleForLocale(language, ConfigLocaleType.SIDE, "Сторона");
                setLocaleForLocale(language, ConfigLocaleType.SIDE_CLIENT, "Клиент");
                setLocaleForLocale(language, ConfigLocaleType.SIDE_SERVER, "Сервер");
                setLocaleForLocale(language, ConfigLocaleType.SIDE_SYNCED, "Синхронизируемый");
                setLocaleForLocale(language, ConfigLocaleType.SIDE_COMMON, "Общий");
                setLocaleForLocale(language, ConfigLocaleType.SCHEMA_VERSION, "Версия схемы");
            }

            case EN_US, default -> {
                setLocaleForLocale(language, ConfigLocaleType.DEFAULT, "Default");
                setLocaleForLocale(language, ConfigLocaleType.DISABLED, "Disabled");
                setLocaleForLocale(language, ConfigLocaleType.PREDEFINED, "Predefined");
                setLocaleForLocale(language, ConfigLocaleType.RANGE, "Valid Range");
                setLocaleForLocale(language, ConfigLocaleType.TYPE, "Type");
                setLocaleForLocale(language, ConfigLocaleType.DISABLE_PAR, "Disable");
                setLocaleForLocale(language, ConfigLocaleType.DISABLED_STATE, "Disabled");
                setLocaleForLocale(language, ConfigLocaleType.CONSTRAINTS, "Constraints");
                setLocaleForLocale(language, ConfigLocaleType.VARIANTS, "Variants");
                setLocaleForLocale(language, ConfigLocaleType.RULES, "Rules");
                setLocaleForLocale(language, ConfigLocaleType.ANY_VARIANT, "Any");
                setLocaleForLocale(language, ConfigLocaleType.NONE_VARIANT, "None");
                setLocaleForLocale(language, ConfigLocaleType.LIST_VARIANT, "Use List");
                setLocaleForLocale(language, ConfigLocaleType.RULE_MODIFIER_CONDITIONAL, "[!] before value - opposite");
                setLocaleForLocale(language, ConfigLocaleType.RULE_MODIFIER_UNIQUE, "Duplicates are not allowed");

                setLocaleForValType(language, ValType.PLUS_MINUS, "Logical");
                setLocaleForValType(language, ValType.DECIMAL, "Decimal Number");
                setLocaleForValType(language, ValType.INTEGRAL, "Integral Number");
                setLocaleForValType(language, ValType.SIMPLE_STRING, "String");
                setLocaleForValType(language, ValType.PERCENT, "Percent");
                setLocaleForValType(language, ValType.UNDEFINED, "Undefined");
                setLocaleForValType(language, ValType.RANDOM_QUANTITY, "Random Quantity", "[min]-[max]:[chance]%");
                setLocaleForValType(language, ValType.SIMPLE_CONDITION, "Condition");
                setLocaleForValType(language, ValType.SIMPLE_LIST, "List", "Value delimiter - [,]. Before start new line - [│] like a section");

                setLocaleForValType(language, ValType.RANGE, "Range");
                setLocaleForValType(language, ValType.TIME, "Time");
                setLocaleForValType(language, ValType.VECTOR3D, "Vector 3D");
                setLocaleForValType(language, ValType.BLOCK_POS, "Block Position");
                setLocaleForValType(language, ValType.ENUM, "Enum");
                setLocaleForValType(language, ValType.COLOR, "Color");
                setLocaleForValType(language, ValType.REGEX, "Regex");
                setLocaleForValType(language, ValType.EXPRESSION, "Expression");
                setLocaleForValType(language, ValType.SIMPLE_TUPLE, "Tuple");
                setLocaleForValType(language, ValType.SIMPLE_MAP, "Map");
                setLocaleForValType(language, ValType.SIMPLE_TABLE, "Table");
                setLocaleForValType(language, ValType.SIMPLE_MATRIX, "Matrix");
                setLocaleForValType(language, ValType.NBT, "NBT");
                setLocaleForValType(language, ValType.MINECRAFT_BLOCK, "Minecraft Block");
                setLocaleForValType(language, ValType.MINECRAFT_ITEM, "Minecraft Item");
                setLocaleForValType(language, ValType.MINECRAFT_ITEM_STACK, "Minecraft Item Stack");
                setLocaleForValType(language, ValType.MINECRAFT_TAG, "Minecraft Tag");
                setLocaleForValType(language, ValType.MINECRAFT_ENTITY, "Minecraft Entity");
                setLocaleForValType(language, ValType.MINECRAFT_DIMENSION, "Minecraft Dimension");
                setLocaleForValType(language, ValType.MINECRAFT_BIOME, "Minecraft Biome");
                setLocaleForValType(language, ValType.MINECRAFT_EFFECT, "Minecraft Effect");
                setLocaleForValType(language, ValType.MINECRAFT_ENCHANTMENT, "Minecraft Enchantment");
                setLocaleForValType(language, ValType.MINECRAFT_PARTICLE, "Minecraft Particle");
                setLocaleForValType(language, ValType.MINECRAFT_SOUND, "Minecraft Sound");

                setLocaleForLocale(language, ConfigLocaleType.GROUP_RULE, "Rule");
                setLocaleForLocale(language, ConfigLocaleType.GROUP_FILTER_LIST, "Filter List");
                setLocaleForLocale(language, ConfigLocaleType.GROUP_VALUE, "Value");
                setLocaleForLocale(language, ConfigLocaleType.GROUP_RANGE, "Range");
                setLocaleForLocale(language, ConfigLocaleType.GROUP_MATCH_VALUE, "Match Value");
                setLocaleForLocale(language, ConfigLocaleType.GROUP_ELSE_VALUE, "Else Value");
                setLocaleForLocale(language, ConfigLocaleType.GROUP_REPLACEMENT, "Replacement");
                setLocaleForLocale(language, ConfigLocaleType.GROUP_FALLBACK, "Fallback");

                setLocaleForLocale(language, ConfigLocaleType.STATE, "State");
                setLocaleForLocale(language, ConfigLocaleType.STATE_FROZEN, "Frozen");
                setLocaleForLocale(language, ConfigLocaleType.STATE_NEW, "New");
                setLocaleForLocale(language, ConfigLocaleType.STATE_DEPRECATED, "Deprecated");
                setLocaleForLocale(language, ConfigLocaleType.STATE_UNUSED, "Unused");
                setLocaleForLocale(language, ConfigLocaleType.STATE_EXPERIMENTAL, "Experimental");
                setLocaleForLocale(language, ConfigLocaleType.SIDE, "Side");
                setLocaleForLocale(language, ConfigLocaleType.SIDE_CLIENT, "Client");
                setLocaleForLocale(language, ConfigLocaleType.SIDE_SERVER, "Server");
                setLocaleForLocale(language, ConfigLocaleType.SIDE_SYNCED, "Synced");
                setLocaleForLocale(language, ConfigLocaleType.SIDE_COMMON, "Common");
                setLocaleForLocale(language, ConfigLocaleType.SCHEMA_VERSION, "Schema Version");
            }
        }
        return this;
    }

    @Override public ConfigDictionaryBuilderImpl setLocaleForLocaleKey(ILocaleType type, String translationKey) {
        Objects.requireNonNull(type);
        Objects.requireNonNull(translationKey);
        owner.requestTranslation(translationKey, translations -> {
            ConfigLang targetLang = fallbackLang != null ? fallbackLang : workingLang;
            if (translations.isEmpty()) setLocaleForLocale(targetLang, type, translationKey);
            else translations.forEach((lang, text) -> setLocaleForLocale(lang, type, text));
        });
        return this;
    }

    @Override public ConfigDictionaryBuilderImpl setLocaleForValTypeKey(IValType type, String translationKey) {
        Objects.requireNonNull(type);
        Objects.requireNonNull(translationKey);
        owner.requestTranslation(translationKey, translations -> {
            ConfigLang targetLang = fallbackLang != null ? fallbackLang : workingLang;
            if (translations.isEmpty()) setLocaleForValType(targetLang, type, translationKey);
            else translations.forEach((lang, text) -> setLocaleForValType(lang, type, text));
        });
        return this;
    }

    @Override public ConfigDictionaryBuilderImpl setLocaleForValTypeKey(IValType type, String nameTranslationKey, String ruleTranslationKey) {
        Objects.requireNonNull(type);
        Objects.requireNonNull(nameTranslationKey);
        Objects.requireNonNull(ruleTranslationKey);

        owner.requestTranslation(nameTranslationKey, nameTranslations ->
                owner.requestTranslation(
                        ruleTranslationKey, ruleTranslations -> {
                            Set<ConfigLang> allLangs = new HashSet<>();
                            allLangs.addAll(nameTranslations.keySet());
                            allLangs.addAll(ruleTranslations.keySet());

                            if (!allLangs.isEmpty()) {
                                for (ConfigLang lang : allLangs) {
                                    String nameStr = nameTranslations.getOrDefault(lang, nameTranslationKey);
                                    String ruleStr = ruleTranslations.getOrDefault(lang, ruleTranslationKey);
                                    setLocaleForValType(lang, type, nameStr, ruleStr);
                                }
                            } else {
                                ConfigLang targetLang = fallbackLang != null ? fallbackLang : workingLang;
                                setLocaleForValType(targetLang, type, nameTranslationKey, ruleTranslationKey);
                            }
                        }
                )
        );
        return this;
    }

    @Override public ConfigDictionaryBuilderImpl setLocaleForLocale(ConfigLang lang, ILocaleType type, @Nullable String displayName) {
        Objects.requireNonNull(lang);
        Objects.requireNonNull(type);
        displayName = MouseStrings.trimWith(displayName, true, '\t');
        if (displayName != null) {
            if (displayName.isEmpty()) throw new IllegalArgumentException("displayName cannot be empty");
            if (displayName.contains("\t")) throw new IllegalArgumentException("displayName cannot contains tabs");
        }
        localeTypes.computeIfAbsent(lang, k -> new HashMap<>()).put(type, displayName);
        return this;
    }

    @Override
    public ConfigDictionaryBuilderImpl setLocaleForValType(ConfigLang lang, IValType type, @Nullable String displayName, @Nullable String ruleString) {
        Objects.requireNonNull(lang);
        Objects.requireNonNull(type);
        displayName = MouseStrings.trimWith(displayName, true, '\t');
        if (displayName != null) {
            if (displayName.isEmpty()) throw new IllegalArgumentException("displayName cannot be empty");
            if (displayName.contains("\t")) throw new IllegalArgumentException("displayName cannot contains tabs");
        }
        localizedValTypes.computeIfAbsent(lang, k -> new HashMap<>()).put(type, displayName);

        if (ruleString != null) {
            ruleString = MouseStrings.trimWith(ruleString, true, '\t');
            if (ruleString.isEmpty()) throw new IllegalArgumentException("ruleString cannot be empty");
            if (ruleString.contains("\t")) throw new IllegalArgumentException("ruleString cannot contains tabs");
            rulesValTypes.computeIfAbsent(lang, k -> new HashMap<>()).put(type, ruleString);
        }
        return this;
    }

    @Override public ConfigDictionaryBuilderImpl setLocaleForValType(ConfigLang lang, IValType type, @Nullable String displayName) {
        return setLocaleForValType(lang, type, displayName, null);
    }

    @Override public ConfigDictionaryBuilderImpl addDefaultThresholdForType(ConfigLang lang, String maxDisplayName, String minDisplayName, IValType... types) {
        Objects.requireNonNull(lang);
        Objects.requireNonNull(types);
        minDisplayName = MouseStrings.trimWith(Objects.requireNonNull(minDisplayName), true, '\t');
        maxDisplayName = MouseStrings.trimWith(Objects.requireNonNull(maxDisplayName), true, '\t');

        Map<IValType, List<Pair<String, String>>> map = defThreshold.computeIfAbsent(lang, k -> new HashMap<>());
        for (IValType type : types) {
            map.computeIfAbsent(Objects.requireNonNull(type), k -> new ArrayList<>())
                    .add(Pair.of(maxDisplayName, minDisplayName));
        }
        return this;
    }

    @Override public ConfigDictionaryBuilderImpl addDefaultUseListForType(ConfigLang lang, String listDisplayName, IValType... types) {
        Objects.requireNonNull(lang);
        Objects.requireNonNull(types);
        listDisplayName = MouseStrings.trimWith(Objects.requireNonNull(listDisplayName), true, '\t');

        Map<IValType, List<String>> map = defUseList.computeIfAbsent(lang, k -> new HashMap<>());
        for (IValType type : types) {
            map.computeIfAbsent(Objects.requireNonNull(type), k -> new ArrayList<>()).add(listDisplayName);
        }
        return this;
    }

    @Override public ConfigDictionaryBuilderImpl addDefaultStandardForType(
            ConfigLang lang, String lowDisplayName, String middleDisplayName, String highDisplayName, IValType... types
    ) {
        Objects.requireNonNull(lang);
        Objects.requireNonNull(types);
        lowDisplayName = MouseStrings.trimWith(Objects.requireNonNull(lowDisplayName), true, '\t');
        middleDisplayName = MouseStrings.trimWith(Objects.requireNonNull(middleDisplayName), true, '\t');
        highDisplayName = MouseStrings.trimWith(Objects.requireNonNull(highDisplayName), true, '\t');

        Map<IValType, List<Triple<String, String, String>>> map = defStandard.computeIfAbsent(lang, k -> new HashMap<>());
        for (IValType type : types) {
            map.computeIfAbsent(Objects.requireNonNull(type), k -> new ArrayList<>())
                    .add(Triple.of(lowDisplayName, middleDisplayName, highDisplayName));
        }
        return this;
    }

    @Override public ConfigDictionaryBuilderImpl setLocaleForLocale(ILocaleType type, @Nullable String displayName) {
        return setLocaleForLocale(workingLang, type, displayName);
    }

    @Override public ConfigDictionaryBuilderImpl setLocaleForValType(IValType type, @Nullable String displayName, @Nullable String ruleString) {
        return setLocaleForValType(workingLang, type, displayName, ruleString);
    }

    @Override public ConfigDictionaryBuilderImpl setLocaleForValType(IValType type, @Nullable String displayName) {
        return setLocaleForValType(workingLang, type, displayName, null);
    }

    @Override public ConfigDictionaryBuilderImpl addDefaultThresholdForType(String maxDisplayName, String minDisplayName, IValType... types) {
        return addDefaultThresholdForType(workingLang, maxDisplayName, minDisplayName, types);
    }

    @Override public ConfigDictionaryBuilderImpl addDefaultUseListForType(String listDisplayName, IValType... types) {
        return addDefaultUseListForType(workingLang, listDisplayName, types);
    }

    @Override public ConfigDictionaryBuilderImpl addDefaultStandardForType(String low, String mid, String high, IValType... types) {
        return addDefaultStandardForType(workingLang, low, mid, high, types);
    }

    @Override public ConfigDictionaryBuilderImpl addDefaultThresholdForTypeKey(
            String maxTranslationKey, String minTranslationKey, IValType... types
    ) {
        Objects.requireNonNull(maxTranslationKey);
        Objects.requireNonNull(minTranslationKey);
        Objects.requireNonNull(types);

        owner.requestTranslation(maxTranslationKey, maxTranslations ->
                owner.requestTranslation(minTranslationKey, minTranslations -> {
                    Set<ConfigLang> allLangs = new HashSet<>();
                    allLangs.addAll(maxTranslations.keySet());
                    allLangs.addAll(minTranslations.keySet());

                    if (!allLangs.isEmpty()) {
                        for (ConfigLang lang : allLangs) {
                            String maxStr = maxTranslations.getOrDefault(lang, maxTranslationKey);
                            String minStr = minTranslations.getOrDefault(lang, minTranslationKey);
                            addDefaultThresholdForType(lang, maxStr, minStr, types);
                        }
                    } else {
                        ConfigLang targetLang = fallbackLang != null ? fallbackLang : workingLang;
                        addDefaultThresholdForType(targetLang, maxTranslationKey, minTranslationKey, types);
                    }
                })
        );
        return this;
    }

    @Override public ConfigDictionaryBuilderImpl addDefaultUseListForTypeKey(String listTranslationKey, IValType... types) {
        Objects.requireNonNull(listTranslationKey);
        Objects.requireNonNull(types);

        owner.requestTranslation(listTranslationKey, translations -> {
            if (!translations.isEmpty()) {
                translations.forEach((lang, text) -> addDefaultUseListForType(lang, text, types));
            } else {
                ConfigLang targetLang = fallbackLang != null ? fallbackLang : workingLang;
                addDefaultUseListForType(targetLang, listTranslationKey, types);
            }
        });
        return this;
    }

    @Override public ConfigDictionaryBuilderImpl addDefaultStandardForTypeKey(
            String lowTranslationKey, String midTranslationKey, String highTranslationKey, IValType... types
    ) {
        Objects.requireNonNull(lowTranslationKey);
        Objects.requireNonNull(midTranslationKey);
        Objects.requireNonNull(highTranslationKey);
        Objects.requireNonNull(types);

        owner.requestTranslation(lowTranslationKey, lowTrans ->
                owner.requestTranslation(midTranslationKey, midTrans ->
                        owner.requestTranslation(highTranslationKey, highTrans -> {
                            Set<ConfigLang> allLangs = new HashSet<>();
                            allLangs.addAll(lowTrans.keySet());
                            allLangs.addAll(midTrans.keySet());
                            allLangs.addAll(highTrans.keySet());

                            if (!allLangs.isEmpty()) {
                                for (ConfigLang lang : allLangs) {
                                    String lowStr  = lowTrans.getOrDefault(lang, lowTranslationKey);
                                    String midStr  = midTrans.getOrDefault(lang, midTranslationKey);
                                    String highStr = highTrans.getOrDefault(lang, highTranslationKey);
                                    addDefaultStandardForType(lang, lowStr, midStr, highStr, types);
                                }
                            } else {
                                ConfigLang targetLang = fallbackLang != null ? fallbackLang : workingLang;
                                addDefaultStandardForType(targetLang, lowTranslationKey, midTranslationKey, highTranslationKey, types);
                            }
                        })
                )
        );
        return this;
    }

    @Nullable
    private <K, V> V lookup(Map<ConfigLang, Map<K, V>> table, K key) {
        Map<K, V> activeMap = table.get(getActiveLanguage());
        if (activeMap != null) {
            V val = activeMap.get(key);
            if (val != null) return val;
        }

        ConfigLang fb = getFallbackLanguage();
        if (fb != getActiveLanguage()) {
            Map<K, V> fallbackMap = table.get(fb);
            if (fallbackMap != null) {
                V val = fallbackMap.get(key);
                if (val != null) return val;
            }
        }

        if (fb != ConfigLang.EN_US && getActiveLanguage() != ConfigLang.EN_US) {
            Map<K, V> enMap = table.get(ConfigLang.EN_US);
            if (enMap != null) return enMap.get(key);
        }

        return null;
    }

    @Override
    public ConfigLang getActiveLanguage() {
        return fixedLang != null ? fixedLang : workingLang;
    }

    @Override
    public ConfigLang getFallbackLanguage() {
        return fallbackLang != null ? fallbackLang : workingLang;
    }

    @Override
    public String getLocaleForType(IValType type) {
        Objects.requireNonNull(type);
        String result = lookup(localizedValTypes, type);
        return result != null ? result : type.getDisplayName();
    }

    @Nullable @Override
    public String getRulesForType(IValType type) {
        Objects.requireNonNull(type);
        return lookup(rulesValTypes, type);
    }

    @Nullable @Override
    public ImmutableList<Pair<String, String>> getDefThresholdForType(IValType type) {
        Objects.requireNonNull(type);
        List<Pair<String, String>> list = lookup(defThreshold, type);
        return list != null ? ImmutableList.copyOf(list) : null;
    }

    @Nullable @Override
    public ImmutableList<String> getDefUseListForType(IValType type) {
        Objects.requireNonNull(type);
        List<String> list = lookup(defUseList, type);
        return list != null ? ImmutableList.copyOf(list) : null;
    }

    @Nullable @Override
    public ImmutableList<Triple<String, String, String>> getDefStandardForType(IValType type) {
        Objects.requireNonNull(type);
        List<Triple<String, String, String>> list = lookup(defStandard, type);
        return list != null ? ImmutableList.copyOf(list) : null;
    }

    @Override
    public List<Pair<DisplayName, DisplayName>> getLocalizedDefThresholdForType(IValType type) {
        Objects.requireNonNull(type);
        int maxCount = 0;
        for (Map<IValType, List<Pair<String, String>>> langMap : defThreshold.values()) {
            List<Pair<String, String>> list = langMap.get(type);
            if (list != null && list.size() > maxCount) maxCount = list.size();
        }
        if (maxCount == 0) return Collections.emptyList();

        List<Pair<DisplayName, DisplayName>> result   = new ArrayList<>(maxCount);
        ConfigLang                           active   = getActiveLanguage();
        ConfigLang                           fallback = getFallbackLanguage();

        for (int i = 0; i < maxCount; i++) {
            Map<ConfigLang, String> maxMap = new EnumMap<>(ConfigLang.class);
            Map<ConfigLang, String> minMap = new EnumMap<>(ConfigLang.class);
            for (Map.Entry<ConfigLang, Map<IValType, List<Pair<String, String>>>> entry : defThreshold.entrySet()) {
                List<Pair<String, String>> list = entry.getValue().get(type);
                if (list != null && i < list.size()) {
                    Pair<String, String> pair = list.get(i);
                    maxMap.put(entry.getKey(), pair.getLeft());
                    minMap.put(entry.getKey(), pair.getRight());
                }
            }
            String      initialMax = maxMap.getOrDefault(active, maxMap.getOrDefault(fallback, "threshold_max_" + i));
            String      initialMin = minMap.getOrDefault(active, minMap.getOrDefault(fallback, "threshold_min_" + i));
            DisplayName maxName    = new DisplayName("internal$threshold_max_" + i, initialMax, maxMap).forLanguage(active, fallback);
            DisplayName minName    = new DisplayName("internal$threshold_min_" + i, initialMin, minMap).forLanguage(active, fallback);
            result.add(Pair.of(maxName, minName));
        }
        return Collections.unmodifiableList(result);
    }

    @Override
    public List<Triple<DisplayName, DisplayName, DisplayName>> getLocalizedDefStandardForType(IValType type) {
        Objects.requireNonNull(type);
        int maxCount = 0;
        for (Map<IValType, List<Triple<String, String, String>>> langMap : defStandard.values()) {
            List<Triple<String, String, String>> list = langMap.get(type);
            if (list != null && list.size() > maxCount) maxCount = list.size();
        }
        if (maxCount == 0) return Collections.emptyList();

        List<Triple<DisplayName, DisplayName, DisplayName>> result   = new ArrayList<>(maxCount);
        ConfigLang                                          active   = getActiveLanguage();
        ConfigLang                                          fallback = getFallbackLanguage();

        for (int i = 0; i < maxCount; i++) {
            Map<ConfigLang, String> lowMap  = new EnumMap<>(ConfigLang.class);
            Map<ConfigLang, String> midMap  = new EnumMap<>(ConfigLang.class);
            Map<ConfigLang, String> highMap = new EnumMap<>(ConfigLang.class);
            for (Map.Entry<ConfigLang, Map<IValType, List<Triple<String, String, String>>>> entry : defStandard.entrySet()) {
                List<Triple<String, String, String>> list = entry.getValue().get(type);
                if (list != null && i < list.size()) {
                    Triple<String, String, String> triple = list.get(i);
                    lowMap.put(entry.getKey(), triple.getLeft());
                    midMap.put(entry.getKey(), triple.getMiddle());
                    highMap.put(entry.getKey(), triple.getRight());
                }
            }
            String initialLow  = lowMap.getOrDefault(active, lowMap.getOrDefault(fallback, "standard_low_" + i));
            String initialMid  = midMap.getOrDefault(active, midMap.getOrDefault(fallback, "standard_mid_" + i));
            String initialHigh = highMap.getOrDefault(active, highMap.getOrDefault(fallback, "standard_high_" + i));

            DisplayName lowName  = new DisplayName("internal$standard_low_" + i, initialLow, lowMap).forLanguage(active, fallback);
            DisplayName midName  = new DisplayName("internal$standard_mid_" + i, initialMid, midMap).forLanguage(active, fallback);
            DisplayName highName = new DisplayName("internal$standard_high_" + i, initialHigh, highMap).forLanguage(active, fallback);
            result.add(Triple.of(lowName, midName, highName));
        }
        return Collections.unmodifiableList(result);
    }

    @Override
    public List<DisplayName> getLocalizedDefUseListForType(IValType type) {
        Objects.requireNonNull(type);
        int maxCount = 0;
        for (Map<IValType, List<String>> langMap : defUseList.values()) {
            List<String> list = langMap.get(type);
            if (list != null && list.size() > maxCount) maxCount = list.size();
        }
        if (maxCount == 0) return Collections.emptyList();

        List<DisplayName> result   = new ArrayList<>(maxCount);
        ConfigLang        active   = getActiveLanguage();
        ConfigLang        fallback = getFallbackLanguage();

        for (int i = 0; i < maxCount; i++) {
            Map<ConfigLang, String> map = new EnumMap<>(ConfigLang.class);
            for (Map.Entry<ConfigLang, Map<IValType, List<String>>> entry : defUseList.entrySet()) {
                List<String> list = entry.getValue().get(type);
                if (list != null && i < list.size()) {
                    map.put(entry.getKey(), list.get(i));
                }
            }
            String initial = map.getOrDefault(active, map.getOrDefault(fallback, "use_list_" + i));
            result.add(new DisplayName("internal$use_list_" + i, initial, map).forLanguage(active, fallback));
        }
        return Collections.unmodifiableList(result);
    }

    @Override
    public String getLocaleForLocale(ILocaleType type) {
        Objects.requireNonNull(type);
        String result = lookup(localeTypes, type);
        return result != null ? result : type.getDisplayName();
    }

    @Override public boolean isDynamicLanguage() { return fixedLang == null; }

    @Override
    public Map<ConfigLang, String> getAllLocalesForLocale(ILocaleType type) {
        Objects.requireNonNull(type);
        Map<ConfigLang, String> result = new EnumMap<>(ConfigLang.class);
        for (Map.Entry<ConfigLang, Map<ILocaleType, String>> entry : localeTypes.entrySet()) {
            String val = entry.getValue().get(type);
            if (val != null) result.put(entry.getKey(), val);
        }
        return result.isEmpty() ? Collections.emptyMap() : Collections.unmodifiableMap(result);
    }

    @Override public MouseConfigBuilderImpl buildDictionary() { return owner; }

    public ConfigDictionaryImpl buildInternal() {
        return new ConfigDictionaryImpl(
                fixedLang == null ? PlatformHelper.getInstance().getGameLanguage() : fixedLang,
                fallbackLang == null ? workingLang : fallbackLang,
                fixedLang,
                localeTypes, defThreshold, defUseList, defStandard, localizedValTypes, rulesValTypes
        );
    }
}