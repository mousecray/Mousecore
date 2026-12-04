/****************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 *************************************************************************** */

package ru.mousecray.mousecore.core.config.build.val.container;

import ru.mousecray.mousecore.api.config.val.container.ConfigValTuple;
import ru.mousecray.mousecore.api.customtype.type.IValType;
import ru.mousecray.mousecore.api.customtype.values.collection.SimpleTupleType;
import ru.mousecray.mousecore.core.config.build.par.AbstractConfigChildBuilderImpl;
import ru.mousecray.mousecore.core.config.build.val.base.AbstractConfigValueBuilderImpl;
import ru.mousecray.mousecore.core.config.val.container.ConfigValTupleImpl;

import java.util.List;
import java.util.function.Consumer;

public final class ConfigTupleBuilderImpl<BUILDER extends AbstractConfigChildBuilderImpl> extends AbstractConfigValueBuilderImpl<BUILDER, ConfigValTuple, SimpleTupleType, ConfigTupleBuilderImpl<BUILDER>> {
    private final List<IValType> schema;

    private ConfigTupleBuilderImpl(BUILDER pb, List<IValType> schema, SimpleTupleType def, SimpleTupleType dis, Consumer<ConfigValTuple> oc) {
        super(pb, def, dis, oc);
        this.schema = schema;
    }

    public static <BUILDER extends AbstractConfigChildBuilderImpl> ConfigTupleBuilderImpl<BUILDER> create(BUILDER pb, List<IValType> schema, SimpleTupleType def, SimpleTupleType dis, Consumer<ConfigValTuple> oc) {
        return new ConfigTupleBuilderImpl<>(pb, schema, def, dis, oc);
    }

    public BUILDER buildTuple() {
        onComplete.accept(
                new ConfigValTupleImpl(
                        schema, defaultValue, disabledValue, null,
                        genConstraints(), genConfigure()
                )
        );
        return parBuilder;
    }
}