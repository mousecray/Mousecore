/*
 * ******************************************************************************
 *  * Copyright © 2026 mousecray
 *  * Licensed under the GNU Lesser General Public License, Version 3.0
 *  *****************************************************************************
 */

package ru.mousecray.mousecore.core.config.build.par.group;

import ru.mousecray.mousecore.api.DisplayName;
import ru.mousecray.mousecore.api.anno.MethodReturnsNonnullByDefault;
import ru.mousecray.mousecore.api.config.build.par.group.ConfigParameterGroupBuilder;
import ru.mousecray.mousecore.api.config.build.par.group.IConfigCustomParGroupBuilder;
import ru.mousecray.mousecore.api.config.build.struct.ConfigDisablerBuilder;
import ru.mousecray.mousecore.api.config.par.group.ConfigParGroup;
import ru.mousecray.mousecore.api.config.sect.ConfigSectBase;
import ru.mousecray.mousecore.api.config.utils.ConfigLang;
import ru.mousecray.mousecore.api.config.utils.ConfigSide;
import ru.mousecray.mousecore.api.customtype.CustomType;
import ru.mousecray.mousecore.api.customtype.type.IValType;
import ru.mousecray.mousecore.api.log.ConsoleColor;
import ru.mousecray.mousecore.api.log.LogPrefixes;
import ru.mousecray.mousecore.core.config.build.MouseConfigBuilderImpl;
import ru.mousecray.mousecore.core.config.build.par.AbstractConfigChildBuilderImpl;
import ru.mousecray.mousecore.core.config.build.struct.ConfigDisablerBuilderImpl;
import ru.mousecray.mousecore.core.config.par.ConfigParDisablerImpl;
import ru.mousecray.mousecore.core.config.sect.ConfigSectBaseImpl;

import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;

@ParametersAreNonnullByDefault
@MethodReturnsNonnullByDefault
public final class ConfigParameterGroupBuilderImpl<T extends CustomType<?>> extends AbstractConfigChildBuilderImpl implements ConfigParameterGroupBuilder<T> {
    public final IValType              valType;
    public final Class<T>              typeClass;
    private      ConfigParGroup<T>     group;
    private      ConfigParDisablerImpl disabler;

    private ConfigParameterGroupBuilderImpl(
            MouseConfigBuilderImpl configBuilder, String path, DisplayName name,
            IValType valType, Class<T> typeClass
    ) {
        super(configBuilder, path, name);
        this.valType = valType;
        this.typeClass = typeClass;
    }

    public static <T extends CustomType<?>> ConfigParameterGroupBuilderImpl<T> create(
            MouseConfigBuilderImpl configBuilder, String path, DisplayName name, IValType valType, Class<T> typeClass
    ) {
        return new ConfigParameterGroupBuilderImpl<>(
                Objects.requireNonNull(configBuilder),
                Objects.requireNonNull(path),
                Objects.requireNonNull(name),
                Objects.requireNonNull(valType),
                Objects.requireNonNull(typeClass)
        );
    }

    @Override
    public ConfigParameterGroupBuilderImpl<T> setCommentKey(String key) {
        super.setCommentKey(key);
        return this;
    }

    @Override
    public ConfigParameterGroupBuilderImpl<T> setDisplayNameKey(String key) {
        super.setDisplayNameKey(key);
        return this;
    }

    @Override
    public ConfigParameterGroupBuilderImpl<T> setComment(@Nullable String comment) {
        super.setComment(comment);
        return this;
    }

    @Override
    public ConfigParameterGroupBuilderImpl<T> setComment(ConfigLang lang, String comment) {
        super.setComment(lang, comment);
        return this;
    }

    @Override
    public ConfigParameterGroupBuilderImpl<T> setDisplayName(String displayName) {
        super.setDisplayName(displayName);
        return this;
    }

    @Override
    public ConfigParameterGroupBuilderImpl<T> setDisplayName(ConfigLang lang, String name) {
        super.setDisplayName(lang, name);
        return this;
    }

    @Override
    public ConfigParameterGroupBuilderImpl<T> setCanBeDisabled() {
        canBeDisabled = true;
        return this;
    }

    @Override
    public void addDisabler(ConfigParDisablerImpl par) {
        disabler = par;
        canBeDisabled = true;
    }

    @Nullable public ConfigParDisablerImpl getDisabler() { return disabler; }
    @Nullable public String getComment()                 { return comment; }

    @Override public ConfigDisablerBuilder<ConfigParameterGroupBuilder<T>> createDisabler(String displayName) {
        return ConfigDisablerBuilderImpl.create(this, Objects.requireNonNull(displayName), false);
    }

    @Override public ConfigDisablerBuilder<ConfigParameterGroupBuilder<T>> createDisabler() {
        return ConfigDisablerBuilderImpl.create(this, "Disabler", true);
    }

    @Override public <TARGET extends CustomType<?>> ConfigConditionalGroupBuilderImpl<T, TARGET> createConditional(
            IValType targetType, Class<TARGET> targetClass, @Nullable Function<String, TARGET> targetCreator
    ) {
        return new ConfigConditionalGroupBuilderImpl<>(this, targetType, targetClass, targetCreator);
    }

    @Override public <TARGET extends CustomType<?>> ConfigConditionalGroupBuilderImpl<T, TARGET> createConditional(
            IValType targetType, Class<TARGET> targetClass
    ) {
        return createConditional(targetType, targetClass, null);
    }

    @Override public <TARGET extends CustomType<?>> ConfigBranchGroupBuilderImpl<T, TARGET> createBranch(
            IValType targetType, Class<TARGET> targetClass, @Nullable Function<String, TARGET> targetCreator
    ) {
        return new ConfigBranchGroupBuilderImpl<>(this, targetType, targetClass, targetCreator);
    }

    @Override public <TARGET extends CustomType<?>> ConfigBranchGroupBuilderImpl<T, TARGET> createBranch(
            IValType targetType, Class<TARGET> targetClass
    ) {
        return createBranch(targetType, targetClass, null);
    }

    @Override public ConfigPhaseGroupBuilderImpl<T> createPhase() {
        return new ConfigPhaseGroupBuilderImpl<>(this);
    }

    @Override public <CONTEXT extends CustomType<?>> ConfigTransformerGroupBuilderImpl<T, CONTEXT> createTransformer(
            IValType contextType, Class<CONTEXT> contextClass, @Nullable Function<String, CONTEXT> contextCreator
    ) {
        return new ConfigTransformerGroupBuilderImpl<>(this, contextType, contextClass, contextCreator);
    }

    @Override public <CONTEXT extends CustomType<?>> ConfigTransformerGroupBuilderImpl<T, CONTEXT> createTransformer(
            IValType contextType, Class<CONTEXT> contextClass
    ) {
        return createTransformer(contextType, contextClass, null);
    }

    @SuppressWarnings("unchecked")
    @Override
    public <T2 extends IConfigCustomParGroupBuilder<T, ? extends ConfigParameterGroupBuilder<T>>> T2 createGroup(T2 builder) {
        Objects.requireNonNull(builder);
        if (builder instanceof ConfigCustomParGroupBuilder<?, ?> coreBuilder) {
            ((ConfigCustomParGroupBuilder<T, ConfigParameterGroupBuilderImpl<T>>) coreBuilder).parBuilder = this;
        }
        return builder;
    }

    @Override public ConfigDisablerBuilder<ConfigParameterGroupBuilder<T>> createDisabler(DisplayName name) {
        return ConfigDisablerBuilderImpl.create(this, Objects.requireNonNull(name), false);
    }

    @Override public ConfigDisablerBuilder<ConfigParameterGroupBuilder<T>> createDisablerKey(String translationKey) {
        return ConfigDisablerBuilderImpl.createKey(this, Objects.requireNonNull(translationKey));
    }

    @Override
    public ConfigParameterGroupBuilderImpl<T> setSide(@Nullable ConfigSide side) {
        super.setSide(side);
        return this;
    }

    @Override
    public ConfigParameterGroupBuilderImpl<T> markDeprecated() {
        super.markDeprecated();
        return this;
    }

    @Override
    public ConfigParameterGroupBuilderImpl<T> markUnused() {
        super.markUnused();
        return this;
    }

    @Override
    public ConfigParameterGroupBuilderImpl<T> markExperimental() {
        super.markExperimental();
        return this;
    }

    @SuppressWarnings("unchecked")
    public void setGroup(ConfigParGroup<?> group) {
        if (this.group != null && configBuilder.logger != null) {
            configBuilder.logger.atWarn()
                    .withPrefix(LogPrefixes.CONFIG)
                    .withStyle(ConsoleColor.YELLOW_BG)
                    .log("Group '{0}' in ConfigParameterGroup '{1}' was overwritten by '{2}'",
                            this.group.getFullInternalName(), getFullName(), group.getFullInternalName());
        }
        this.group = (ConfigParGroup<T>) group;
    }

    @Override
    public ConfigParameterGroupBuilderImpl<T> setThreadSafe() {
        super.setThreadSafe();
        return this;
    }

    @Override public MouseConfigBuilderImpl buildParameterGroup() {
        if (group == null) throw new IllegalStateException("ConfigParameterGroup '" + getFullName() + "' doesn't contain a group");

        if (path.length() > 1) {
            String parentPath      = path.substring(0, path.length() - 1);
            int    lastDot         = parentPath.lastIndexOf('.');
            String grandParentPath = lastDot >= 0 ? parentPath.substring(0, lastDot + 1) : ".";
            String parentName      = lastDot >= 0 ? parentPath.substring(lastDot + 1) : parentPath;

            List<ConfigSectBase> parentSections = configBuilder.sections.get(grandParentPath);
            if (parentSections != null) {
                for (ConfigSectBase base : parentSections) {
                    if (base.getName().getInternalName().equals(parentName)) {
                        if (base.canBeDisabled() != canBeDisabled) {
                            canBeDisabled = base.canBeDisabled();
                            if (configBuilder.logger != null && !configBuilder.autoDisable) {
                                configBuilder.logger.atWarn()
                                        .withPrefix(LogPrefixes.CONFIG)
                                        .withStyle(ConsoleColor.YELLOW_BG)
                                        .log("Parent section of ConfigParameterGroup '{0}' has 'canBeDisabled={1}'. Group updated to match",
                                                getFullName(), canBeDisabled);
                            }
                        }
                        break;
                    }
                }
            }
        }

        if (group instanceof ConfigSectBaseImpl groupImpl) applyMetadata(groupImpl);
        configBuilder.putParameter(path, group);
        return configBuilder;
    }
}