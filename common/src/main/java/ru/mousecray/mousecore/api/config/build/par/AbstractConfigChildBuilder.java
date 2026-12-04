/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.config.build.par;

import ru.mousecray.mousecore.api.config.utils.ConfigLang;
import ru.mousecray.mousecore.api.config.utils.ConfigSide;

import javax.annotation.Nullable;

public interface AbstractConfigChildBuilder {
    AbstractConfigChildBuilder setComment(@Nullable String comment);
    @SuppressWarnings("UnusedReturnValue") AbstractConfigChildBuilder setComment(ConfigLang lang, String comment);
    AbstractConfigChildBuilder setCommentKey(String translationKey);
    AbstractConfigChildBuilder setDisplayName(String displayName);
    @SuppressWarnings("UnusedReturnValue") AbstractConfigChildBuilder setDisplayName(ConfigLang lang, String displayName);
    AbstractConfigChildBuilder setDisplayNameKey(String translationKey);
    AbstractConfigChildBuilder setCanBeDisabled();
    AbstractConfigChildBuilder setSide(@Nullable ConfigSide side);
    @SuppressWarnings("UnusedReturnValue") AbstractConfigChildBuilder markDeprecated();
    @SuppressWarnings("UnusedReturnValue") AbstractConfigChildBuilder markUnused();
    @SuppressWarnings("UnusedReturnValue") AbstractConfigChildBuilder markExperimental();
    @SuppressWarnings("UnusedReturnValue") AbstractConfigChildBuilder setThreadSafe();
}