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

public interface ConfigSectionBuilder extends AbstractConfigChildBuilder {
    ConfigDisablerBuilder<ConfigSectionBuilder> createDisabler(String displayName);
    ConfigDisablerBuilder<ConfigSectionBuilder> createDisabler();
    ConfigDisablerBuilder<ConfigSectionBuilder> createDisabler(DisplayName name);
    ConfigDisablerBuilder<ConfigSectionBuilder> createDisablerKey(String translationKey);
    MouseConfigBuilder buildSection();
}