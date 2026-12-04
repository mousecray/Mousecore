/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.config.build.struct;

import ru.mousecray.mousecore.api.config.build.MouseConfigBuilder;
import ru.mousecray.mousecore.api.config.utils.ConfigDictionary;
import ru.mousecray.mousecore.api.config.utils.ConfigLang;
import ru.mousecray.mousecore.api.config.val.ILocaleType;
import ru.mousecray.mousecore.api.customtype.type.IValType;

import javax.annotation.Nullable;

public interface ConfigDictionaryBuilder extends ConfigDictionary {
    ConfigDictionaryBuilder setBaseLanguage(ConfigLang lang);
    ConfigDictionaryBuilder setFallbackLanguage(ConfigLang lang);
    ConfigDictionaryBuilder setFixedLanguage(ConfigLang lang);
    ConfigDictionaryBuilder setDynamicLanguage();
    ConfigDictionaryBuilder setDefaults();
    ConfigDictionaryBuilder setDefaults(ConfigLang... langs);
    ConfigDictionaryBuilder setDefaultForLanguage(ConfigLang language);
    ConfigDictionaryBuilder setLocaleForLocaleKey(ILocaleType type, String translationKey);
    ConfigDictionaryBuilder setLocaleForValTypeKey(IValType type, String translationKey);
    ConfigDictionaryBuilder setLocaleForValTypeKey(IValType type, String nameTranslationKey, String ruleTranslationKey);
    ConfigDictionaryBuilder setLocaleForLocale(ConfigLang lang, ILocaleType type, @Nullable String displayName);
    ConfigDictionaryBuilder setLocaleForValType(ConfigLang lang, IValType type, @Nullable String displayName, @Nullable String ruleString);
    ConfigDictionaryBuilder setLocaleForValType(ConfigLang lang, IValType type, @Nullable String displayName);
    ConfigDictionaryBuilder addDefaultThresholdForType(ConfigLang lang, String maxDisplayName, String minDisplayName, IValType... types);
    ConfigDictionaryBuilder addDefaultUseListForType(ConfigLang lang, String listDisplayName, IValType... types);
    ConfigDictionaryBuilder addDefaultStandardForType(
            ConfigLang lang, String lowDisplayName, String middleDisplayName, String highDisplayName, IValType... types
    );
    ConfigDictionaryBuilder setLocaleForLocale(ILocaleType type, @Nullable String displayName);
    ConfigDictionaryBuilder setLocaleForValType(IValType type, @Nullable String displayName, @Nullable String ruleString);
    ConfigDictionaryBuilder setLocaleForValType(IValType type, @Nullable String displayName);
    ConfigDictionaryBuilder addDefaultThresholdForType(String maxDisplayName, String minDisplayName, IValType... types);
    ConfigDictionaryBuilder addDefaultUseListForType(String listDisplayName, IValType... types);
    ConfigDictionaryBuilder addDefaultStandardForType(String low, String mid, String high, IValType... types);
    ConfigDictionaryBuilder addDefaultThresholdForTypeKey(
            String maxTranslationKey, String minTranslationKey, IValType... types
    );
    ConfigDictionaryBuilder addDefaultUseListForTypeKey(String listTranslationKey, IValType... types);
    ConfigDictionaryBuilder addDefaultStandardForTypeKey(
            String lowTranslationKey, String midTranslationKey, String highTranslationKey, IValType... types
    );
    MouseConfigBuilder buildDictionary();
}