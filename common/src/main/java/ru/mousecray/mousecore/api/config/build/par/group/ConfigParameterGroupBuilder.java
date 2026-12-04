/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.config.build.par.group;

import ru.mousecray.mousecore.api.DisplayName;
import ru.mousecray.mousecore.api.config.build.MouseConfigBuilder;
import ru.mousecray.mousecore.api.config.build.par.AbstractConfigChildBuilder;
import ru.mousecray.mousecore.api.config.build.struct.ConfigDisablerBuilder;
import ru.mousecray.mousecore.api.customtype.CustomType;
import ru.mousecray.mousecore.api.customtype.type.IValType;

import javax.annotation.Nullable;
import java.util.function.Function;

public interface ConfigParameterGroupBuilder<T extends CustomType<?>> extends AbstractConfigChildBuilder {
    ConfigDisablerBuilder<ConfigParameterGroupBuilder<T>> createDisabler(String displayName);
    ConfigDisablerBuilder<ConfigParameterGroupBuilder<T>> createDisabler();
    ConfigDisablerBuilder<ConfigParameterGroupBuilder<T>> createDisabler(DisplayName name);
    ConfigDisablerBuilder<ConfigParameterGroupBuilder<T>> createDisablerKey(String translationKey);

    <TARGET extends CustomType<?>> ConfigConditionalGroupBuilder<T, TARGET> createConditional(
            IValType targetType, Class<TARGET> targetClass, @Nullable Function<String, TARGET> targetCreator
    );
    <TARGET extends CustomType<?>> ConfigConditionalGroupBuilder<T, TARGET> createConditional(
            IValType targetType, Class<TARGET> targetClass
    );
    <TARGET extends CustomType<?>> ConfigBranchGroupBuilder<T, TARGET> createBranch(
            IValType targetType, Class<TARGET> targetClass, @Nullable Function<String, TARGET> targetCreator
    );
    <TARGET extends CustomType<?>> ConfigBranchGroupBuilder<T, TARGET> createBranch(
            IValType targetType, Class<TARGET> targetClass
    );
    ConfigPhaseGroupBuilder<T> createPhase();
    <CONTEXT extends CustomType<?>> ConfigTransformerGroupBuilder<T, CONTEXT> createTransformer(
            IValType contextType, Class<CONTEXT> contextClass, @Nullable Function<String, CONTEXT> contextCreator
    );
    <CONTEXT extends CustomType<?>> ConfigTransformerGroupBuilder<T, CONTEXT> createTransformer(
            IValType contextType, Class<CONTEXT> contextClass
    );
    <T2 extends IConfigCustomParGroupBuilder<T, ConfigParameterGroupBuilder<T>>> T2 createGroup(T2 builder);
    MouseConfigBuilder buildParameterGroup();
}