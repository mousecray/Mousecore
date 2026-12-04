/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.core.config.build.val.minecraft;

import ru.mousecray.mousecore.api.anno.MethodReturnsNonnullByDefault;
import ru.mousecray.mousecore.api.config.build.par.AbstractConfigChildBuilder;
import ru.mousecray.mousecore.api.config.build.val.minecraft.ConfigItemBuilder;
import ru.mousecray.mousecore.api.config.val.minecraft.ConfigValItem;
import ru.mousecray.mousecore.api.customtype.values.minecraft.MinecraftItemType;
import ru.mousecray.mousecore.core.config.build.val.base.AbstractConfigValueBuilderImpl;
import ru.mousecray.mousecore.core.config.val.minecraft.ConfigValItemImpl;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.Objects;
import java.util.function.Consumer;

@MethodReturnsNonnullByDefault
@ParametersAreNonnullByDefault
public final class ConfigItemBuilderImpl<BUILDER extends AbstractConfigChildBuilder>
        extends AbstractConfigValueBuilderImpl<BUILDER, ConfigValItem, MinecraftItemType, ConfigItemBuilder<BUILDER>>
        implements ConfigItemBuilder<BUILDER> {

    private ConfigItemBuilderImpl(BUILDER parBuilder, Consumer<ConfigValItem> onComplete) {
        super(parBuilder, MinecraftItemType.AIR, MinecraftItemType.AIR, onComplete);
    }

    public static <BUILDER extends AbstractConfigChildBuilder> ConfigItemBuilderImpl<BUILDER> create(
            BUILDER parBuilder, Consumer<ConfigValItem> onComplete
    ) {
        return new ConfigItemBuilderImpl<>(Objects.requireNonNull(parBuilder), onComplete);
    }

    @Override public BUILDER buildItem() {
        onComplete.accept(
                new ConfigValItemImpl(
                        defaultValue, disabledValue, null,
                        genConstraints(), genConfigure()
                )
        );
        return parBuilder;
    }
}