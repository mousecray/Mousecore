/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.config.build.struct;

import ru.mousecray.mousecore.api.DisplayName;
import ru.mousecray.mousecore.api.config.build.MouseConfigBuilder;
import ru.mousecray.mousecore.api.config.build.par.AbstractConfigChildBuilder;
import ru.mousecray.mousecore.api.config.utils.ConfigLang;
import ru.mousecray.mousecore.api.config.utils.ConfigSide;

import javax.annotation.Nullable;

public interface ConfigSectionBuilder extends AbstractConfigChildBuilder {
    ConfigDisablerBuilder<ConfigSectionBuilder> createDisabler(String displayName);
    ConfigDisablerBuilder<ConfigSectionBuilder> createDisabler();
    ConfigDisablerBuilder<ConfigSectionBuilder> createDisabler(DisplayName name);
    ConfigDisablerBuilder<ConfigSectionBuilder> createDisablerKey(String translationKey);
    MouseConfigBuilder buildSection();

    @Override ConfigSectionBuilder setComment(@Nullable String comment);
    @Override ConfigSectionBuilder setComment(ConfigLang lang, String comment);
    @Override ConfigSectionBuilder setCommentKey(String translationKey);
    @Override ConfigSectionBuilder setDisplayName(String displayName);
    @Override ConfigSectionBuilder setDisplayName(ConfigLang lang, String displayName);
    @Override ConfigSectionBuilder setDisplayNameKey(String translationKey);
    @Override ConfigSectionBuilder setCanBeDisabled();
    @Override ConfigSectionBuilder setSide(@Nullable ConfigSide side);
    @Override ConfigSectionBuilder markDeprecated();
    @Override ConfigSectionBuilder markUnused();
    @Override ConfigSectionBuilder markExperimental();
    @Override ConfigSectionBuilder setThreadSafe();
}