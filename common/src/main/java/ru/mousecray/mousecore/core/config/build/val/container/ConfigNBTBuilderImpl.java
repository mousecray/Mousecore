/****************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 *************************************************************************** */

package ru.mousecray.mousecore.core.config.build.val.container;

import ru.mousecray.mousecore.api.config.build.par.AbstractConfigChildBuilder;
import ru.mousecray.mousecore.api.config.build.val.container.ConfigNBTBuilder;
import ru.mousecray.mousecore.api.config.val.container.ConfigValNBT;
import ru.mousecray.mousecore.api.customtype.values.collection.NBTType;
import ru.mousecray.mousecore.core.config.build.val.base.AbstractConfigValueBuilderImpl;
import ru.mousecray.mousecore.core.config.val.container.ConfigValNBTImpl;

import java.util.function.Consumer;

public final class ConfigNBTBuilderImpl<BUILDER extends AbstractConfigChildBuilder>
        extends AbstractConfigValueBuilderImpl<BUILDER, ConfigValNBT, NBTType, ConfigNBTBuilder<BUILDER>>
        implements ConfigNBTBuilder<BUILDER> {
    private ConfigNBTBuilderImpl(BUILDER pb, Consumer<ConfigValNBT> oc) {
        super(pb, NBTType.EMPTY, NBTType.EMPTY, oc);
    }

    public static <BUILDER extends AbstractConfigChildBuilder> ConfigNBTBuilderImpl<BUILDER> create(BUILDER pb, Consumer<ConfigValNBT> oc) {
        return new ConfigNBTBuilderImpl<>(pb, oc);
    }

    @Override public BUILDER buildNBT() {
        onComplete.accept(
                new ConfigValNBTImpl(
                        defaultValue, disabledValue, null,
                        genConstraints(), genConfigure()
                )
        );
        return parBuilder;
    }
}