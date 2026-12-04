/*
 * ******************************************************************************
 *  * Copyright © 2026 mousecray
 *  * Licensed under the GNU Lesser General Public License, Version 3.0
 *  *****************************************************************************
 */

package ru.mousecray.mousecore.core.config.build.val;

import ru.mousecray.mousecore.api.anno.MethodReturnsNonnullByDefault;
import ru.mousecray.mousecore.api.config.val.other.ConfigValString;
import ru.mousecray.mousecore.api.customtype.values.other.StringType;
import ru.mousecray.mousecore.core.config.build.par.AbstractConfigChildBuilderImpl;
import ru.mousecray.mousecore.core.config.build.val.base.AbstractConfigValueBuilderImpl;
import ru.mousecray.mousecore.core.config.val.other.ConfigValStringImpl;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.Objects;
import java.util.function.Consumer;

@MethodReturnsNonnullByDefault
@ParametersAreNonnullByDefault
public final class ConfigStringBuilderImpl<BUILDER extends AbstractConfigChildBuilderImpl>
        extends AbstractConfigValueBuilderImpl<BUILDER, ConfigValString, StringType, ConfigStringBuilderImpl<BUILDER>> {
    private String specificDataType;

    private ConfigStringBuilderImpl(BUILDER parBuilder, Consumer<ConfigValString> onComplete) {
        super(parBuilder, StringType.NULL, StringType.NULL, onComplete);
    }
    public static <BUILDER extends AbstractConfigChildBuilderImpl> ConfigStringBuilderImpl<BUILDER> create(
            BUILDER parBuilder, Consumer<ConfigValString> onComplete
    ) {
        return new ConfigStringBuilderImpl<>(Objects.requireNonNull(parBuilder), onComplete);
    }

    public ConfigStringBuilderImpl<BUILDER> setStringFormatHint(String formatHint) {
        Objects.requireNonNull(formatHint);
        specificDataType = formatHint;
        return this;
    }

    public BUILDER buildString() {
        onComplete.accept(
                new ConfigValStringImpl(
                        defaultValue, disabledValue,
                        specificDataType,
                        genConstraints(),
                        genConfigure()
                )
        );
        return parBuilder;
    }
}