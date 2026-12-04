/*
 * ******************************************************************************
 *  * Copyright © 2026 mousecray
 *  * Licensed under the GNU Lesser General Public License, Version 3.0
 *  *****************************************************************************
 */

package ru.mousecray.mousecore.core.config.build.par.group;

import ru.mousecray.mousecore.api.DisplayName;
import ru.mousecray.mousecore.api.anno.MethodReturnsNonnullByDefault;
import ru.mousecray.mousecore.api.config.build.par.group.IConfigCustomParGroupBuilder;
import ru.mousecray.mousecore.api.config.par.group.ConfigParGroup;
import ru.mousecray.mousecore.api.customtype.CustomType;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.Objects;

@MethodReturnsNonnullByDefault
@ParametersAreNonnullByDefault
public abstract class ConfigCustomParGroupBuilder<VAL extends CustomType<?>, BUILDER extends ConfigParameterGroupBuilderImpl<VAL>>
        implements IConfigCustomParGroupBuilder<VAL, BUILDER> {
    public BUILDER parBuilder;

    protected abstract ConfigParGroup<VAL> createGroup(DisplayName groupName);

    @Override public final BUILDER buildGroup() {
        ConfigParGroup<VAL> val = createGroup(parBuilder.name);
        Objects.requireNonNull(val);
        parBuilder.setGroup(val);
        return parBuilder;
    }
}