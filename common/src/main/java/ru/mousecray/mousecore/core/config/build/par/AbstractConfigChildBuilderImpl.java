/*
 * ******************************************************************************
 *  * Copyright © 2026 mousecray
 *  * Licensed under the GNU Lesser General Public License, Version 3.0
 *  *****************************************************************************
 */

package ru.mousecray.mousecore.core.config.build.par;

import ru.mousecray.mousecore.api.DisplayName;
import ru.mousecray.mousecore.api.config.utils.ConfigDictionary;
import ru.mousecray.mousecore.api.config.utils.ConfigLang;
import ru.mousecray.mousecore.api.config.utils.ConfigSide;
import ru.mousecray.mousecore.api.config.utils.ConfigState;
import ru.mousecray.mousecore.core.config.build.MouseConfigBuilderImpl;
import ru.mousecray.mousecore.core.config.par.ConfigParDisablerImpl;
import ru.mousecray.mousecore.core.config.sect.ConfigSectBaseImpl;

import javax.annotation.Nullable;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Objects;

public abstract class AbstractConfigChildBuilderImpl {
    public final        MouseConfigBuilderImpl configBuilder;
    public final        String                 path;
    public final        DisplayName            name;
    protected           boolean                canBeDisabled;
    @Nullable protected String                 comment;
    @Nullable protected ConfigSide             side;
    protected final     EnumSet<ConfigState>   manualStates = EnumSet.noneOf(ConfigState.class);

    protected final Map<ConfigLang, String> localizedComments     = new EnumMap<>(ConfigLang.class);
    protected final Map<ConfigLang, String> localizedDisplayNames = new EnumMap<>(ConfigLang.class);

    protected boolean            threadSafe;
    private   ConfigSectBaseImpl builtTarget;

    protected AbstractConfigChildBuilderImpl(MouseConfigBuilderImpl configBuilder, String path, DisplayName name) {
        this.configBuilder = configBuilder;
        this.path = path;
        this.name = name;
    }

    protected AbstractConfigChildBuilderImpl(MouseConfigBuilderImpl configBuilder, DisplayName name) {
        this(configBuilder, null, name);
    }

    public AbstractConfigChildBuilderImpl setComment(@Nullable String comment) {
        this.comment = comment;
        if (comment != null) localizedComments.put(ConfigLang.EN_US, comment);
        return this;
    }

    @SuppressWarnings("UnusedReturnValue")
    public AbstractConfigChildBuilderImpl setComment(ConfigLang lang, String comment) {
        Objects.requireNonNull(lang);
        Objects.requireNonNull(comment);
        localizedComments.put(lang, comment);
        return this;
    }

    public AbstractConfigChildBuilderImpl setCommentKey(String translationKey) {
        Objects.requireNonNull(translationKey);
        configBuilder.requestTranslation(translationKey, translations -> {
            if (translations.isEmpty()) setComment(ConfigLang.EN_US, translationKey);
            else translations.forEach(this::setComment);

            if (builtTarget != null) builtTarget.setLocalizedComments(localizedComments);
        });
        return this;
    }

    public AbstractConfigChildBuilderImpl setDisplayName(String displayName) {
        Objects.requireNonNull(displayName);
        localizedDisplayNames.put(ConfigLang.EN_US, displayName);
        return this;
    }

    @SuppressWarnings("UnusedReturnValue")
    public AbstractConfigChildBuilderImpl setDisplayName(ConfigLang lang, String displayName) {
        Objects.requireNonNull(lang);
        Objects.requireNonNull(displayName);
        localizedDisplayNames.put(lang, displayName);
        return this;
    }

    public AbstractConfigChildBuilderImpl setDisplayNameKey(String translationKey) {
        Objects.requireNonNull(translationKey);
        configBuilder.requestTranslation(translationKey, translations -> {
            if (translations.isEmpty()) setDisplayName(ConfigLang.EN_US, translationKey);
            else translations.forEach(this::setDisplayName);

            if (builtTarget != null) builtTarget.setLocalizedDisplayNames(localizedDisplayNames);
        });
        return this;
    }

    public AbstractConfigChildBuilderImpl setCanBeDisabled() {
        canBeDisabled = true;
        return this;
    }

    @Nullable
    public ConfigDictionary getDictionary() {
        return hasDictionary() ? configBuilder.getDictionary() : null;
    }

    public boolean hasDictionary() {
        return configBuilder != null && configBuilder.hasDictionary();
    }

    protected String getFullName()                     { return path + name.getInternalName(); }
    public void addDisabler(ConfigParDisablerImpl par) { }

    public AbstractConfigChildBuilderImpl setSide(@Nullable ConfigSide side) {
        this.side = side;
        return this;
    }

    @SuppressWarnings("UnusedReturnValue")
    public AbstractConfigChildBuilderImpl markDeprecated() {
        manualStates.add(ConfigState.DEPRECATED);
        return this;
    }

    @SuppressWarnings("UnusedReturnValue")
    public AbstractConfigChildBuilderImpl markUnused() {
        manualStates.add(ConfigState.UNUSED);
        return this;
    }

    @SuppressWarnings("UnusedReturnValue")
    public AbstractConfigChildBuilderImpl markExperimental() {
        manualStates.add(ConfigState.EXPERIMENTAL);
        return this;
    }

    protected void applyMetadata(ConfigSectBaseImpl target) {
        builtTarget = target;
        if (side != null) target.setExplicitSide(side);
        if (!manualStates.isEmpty()) target.addManualStates(manualStates);
        if (threadSafe) target.setThreadSafe(true);
        if (!localizedComments.isEmpty()) target.setLocalizedComments(localizedComments);
        if (!localizedDisplayNames.isEmpty()) target.setLocalizedDisplayNames(localizedDisplayNames);
    }

    @SuppressWarnings("UnusedReturnValue")
    public AbstractConfigChildBuilderImpl setThreadSafe() {
        threadSafe = true;
        return this;
    }
}