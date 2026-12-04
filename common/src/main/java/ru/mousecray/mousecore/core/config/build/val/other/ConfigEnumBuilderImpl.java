/****************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 *************************************************************************** */

package ru.mousecray.mousecore.core.config.build.val.other;

import ru.mousecray.mousecore.api.anno.MethodReturnsNonnullByDefault;
import ru.mousecray.mousecore.api.config.val.other.ConfigValEnum;
import ru.mousecray.mousecore.api.customtype.values.other.EnumType;
import ru.mousecray.mousecore.core.config.build.par.AbstractConfigChildBuilderImpl;
import ru.mousecray.mousecore.core.config.build.val.base.AbstractConfigValueBuilderImpl;
import ru.mousecray.mousecore.core.config.val.other.ConfigValEnumImpl;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.Objects;
import java.util.function.Consumer;

@MethodReturnsNonnullByDefault
@ParametersAreNonnullByDefault
public final class ConfigEnumBuilderImpl<E extends Enum<E>, BUILDER extends AbstractConfigChildBuilderImpl>
        extends AbstractConfigValueBuilderImpl<BUILDER, ConfigValEnum<E>, EnumType<E>, ConfigEnumBuilderImpl<E, BUILDER>> {

    private final Class<E> enumClass;

    private ConfigEnumBuilderImpl(BUILDER parBuilder, Class<E> enumClass, Consumer<ConfigValEnum<E>> onComplete) {
        super(parBuilder, EnumType.create(enumClass.getEnumConstants()[0]), EnumType.create(enumClass.getEnumConstants()[0]), onComplete);
        this.enumClass = enumClass;
    }

    public static <E extends Enum<E>, BUILDER extends AbstractConfigChildBuilderImpl> ConfigEnumBuilderImpl<E, BUILDER> create(
            BUILDER parBuilder, Class<E> enumClass, Consumer<ConfigValEnum<E>> onComplete
    ) {
        return new ConfigEnumBuilderImpl<>(Objects.requireNonNull(parBuilder), Objects.requireNonNull(enumClass), onComplete);
    }

    public BUILDER buildEnum() {
        onComplete.accept(
                new ConfigValEnumImpl<>(
                        enumClass, defaultValue, disabledValue, null,
                        genConstraints(), genConfigure()
                )
        );
        return parBuilder;
    }
}