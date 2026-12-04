/*******************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 ******************************************************************************/

package ru.mousecray.mousecore.api.config.utils;

import com.google.common.collect.ImmutableList;
import org.apache.commons.lang3.tuple.Pair;
import org.apache.commons.lang3.tuple.Triple;
import ru.mousecray.mousecore.api.DisplayName;
import ru.mousecray.mousecore.api.config.val.ILocaleType;
import ru.mousecray.mousecore.api.customtype.type.IValType;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Map;

public interface ConfigDictionary {
    ConfigLang getActiveLanguage();
    ConfigLang getFallbackLanguage();

    String getLocaleForType(IValType type);
    @Nullable String getRulesForType(IValType type);
    String getLocaleForLocale(ILocaleType type);

    @Nullable ImmutableList<Pair<String, String>> getDefThresholdForType(IValType type);
    @Nullable ImmutableList<String> getDefUseListForType(IValType type);
    @Nullable ImmutableList<Triple<String, String, String>> getDefStandardForType(IValType type);

    List<Pair<DisplayName, DisplayName>> getLocalizedDefThresholdForType(IValType type);
    List<Triple<DisplayName, DisplayName, DisplayName>> getLocalizedDefStandardForType(IValType type);
    List<DisplayName> getLocalizedDefUseListForType(IValType type);

    boolean isDynamicLanguage();
    Map<ConfigLang, String> getAllLocalesForLocale(ILocaleType type);
}