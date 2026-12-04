/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.core.config.build.val.list;

import ru.mousecray.mousecore.api.config.build.par.AbstractConfigChildBuilder;
import ru.mousecray.mousecore.api.config.build.val.list.ConfigOtherListBuilder;
import ru.mousecray.mousecore.api.config.val.base.ConfigValSimpleList;
import ru.mousecray.mousecore.api.customtype.OtherType;
import ru.mousecray.mousecore.api.customtype.type.IValType;
import ru.mousecray.mousecore.api.customtype.values.collection.SimpleListType;
import ru.mousecray.mousecore.core.config.build.val.base.AbstractConfigSimpleListBuilderImpl;
import ru.mousecray.mousecore.core.config.val.container.list.ConfigValSimpleListOtherImpl;

import java.util.Collections;
import java.util.function.Consumer;
import java.util.function.Function;

public final class ConfigOtherListBuilderImpl<T extends OtherType<?>, BUILDER extends AbstractConfigChildBuilder>
        extends AbstractConfigSimpleListBuilderImpl<BUILDER, T, ConfigOtherListBuilder<T, BUILDER>>
        implements ConfigOtherListBuilder<T, BUILDER> {

    private final IValType            valType;
    private final Function<String, T> valCreator;

    private ConfigOtherListBuilderImpl(BUILDER pb, IValType valType, Function<String, T> valCreator, Consumer<ConfigValSimpleList<?>> oc) {
        super(pb, oc);
        this.valType = valType;
        this.valCreator = valCreator;
    }

    public static <T extends OtherType<?>, BUILDER extends AbstractConfigChildBuilder> ConfigOtherListBuilderImpl<T, BUILDER> create(
            BUILDER pb, IValType valType, Function<String, T> valCreator, Consumer<ConfigValSimpleList<?>> oc) {
        return new ConfigOtherListBuilderImpl<>(pb, valType, valCreator, oc);
    }

    @Override public IValType getComponentValType()      { return valType; }
    @Override public Function<String, T> getValCreator() { return valCreator; }

    @Override public BUILDER buildOtherList() {
        SimpleListType<T> def = resolveValue(rawDefaultEntries, "defaultValue");
        if (def == null) def = SimpleListType.create(valType, conditional, unique, valCreator, Collections.emptyList());

        SimpleListType<T> dis = resolveValue(rawDisabledEntries, "disabledValue");
        if (dis == null) dis = SimpleListType.create(valType, conditional, unique, valCreator, Collections.emptyList());

        onComplete.accept(new ConfigValSimpleListOtherImpl<>(
                conditional, unique, valCreator, def, dis,
                genConstraints(), genConfigure()
        ));
        return parBuilder;
    }
}