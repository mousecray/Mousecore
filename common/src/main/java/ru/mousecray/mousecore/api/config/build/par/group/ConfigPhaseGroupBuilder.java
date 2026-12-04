/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.config.build.par.group;

import ru.mousecray.mousecore.api.DisplayName;
import ru.mousecray.mousecore.api.config.build.par.AbstractConfigChildBuilder;
import ru.mousecray.mousecore.api.config.val.ConfigVal;
import ru.mousecray.mousecore.api.customtype.CustomType;

public interface ConfigPhaseGroupBuilder<VAL extends CustomType<?>> extends AbstractConfigChildBuilder {
    ConfigPhaseGroupBuilder<VAL> setFallback(DisplayName name, ConfigVal<VAL> fallbackVal);
    ConfigPhaseGroupBuilder<VAL> setFallback(String displayName, ConfigVal<VAL> fallbackVal);
    ConfigPhaseGroupBuilder<VAL> setFallbackKey(String translationKey, ConfigVal<VAL> fallbackVal);
    ConfigPhaseGroupBuilder<VAL> setFallback(ConfigVal<VAL> fallbackVal);
    ConfigPhaseGroupBuilder<VAL> addPhase(
            DisplayName phaseName,
            ConfigVal<VAL> phaseValue,
            double minRange,
            double maxRange
    );
    ConfigPhaseGroupBuilder<VAL> addPhase(
            String phaseName,
            ConfigVal<VAL> phaseValue,
            double minRange,
            double maxRange
    );
    ConfigPhaseGroupBuilder<VAL> addPhaseKey(
            String phaseNameKey,
            ConfigVal<VAL> phaseValue,
            double minRange,
            double maxRange
    );
    ConfigParameterGroupBuilder<VAL> buildPhaseGroup();
}
