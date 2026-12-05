/*
 * ******************************************************************************
 *  * Copyright © 2026 mousecray
 *  * Licensed under the GNU Lesser General Public License, Version 3.0
 *  *****************************************************************************
 */

package ru.mousecray.mousecore.core.config.build.par;

import ru.mousecray.mousecore.api.DisplayName;
import ru.mousecray.mousecore.api.anno.MethodReturnsNonnullByDefault;
import ru.mousecray.mousecore.api.config.build.par.ConfigParameterBuilder;
import ru.mousecray.mousecore.api.config.build.val.ConfigListBuilder;
import ru.mousecray.mousecore.api.config.build.val.ConfigPlusMinusBuilder;
import ru.mousecray.mousecore.api.config.build.val.ConfigStringBuilder;
import ru.mousecray.mousecore.api.config.build.val.IConfigValueBuilder;
import ru.mousecray.mousecore.api.config.build.val.container.*;
import ru.mousecray.mousecore.api.config.build.val.minecraft.*;
import ru.mousecray.mousecore.api.config.build.val.number.*;
import ru.mousecray.mousecore.api.config.build.val.other.ConfigColorBuilder;
import ru.mousecray.mousecore.api.config.build.val.other.ConfigEnumBuilder;
import ru.mousecray.mousecore.api.config.build.val.other.ConfigExpressionBuilder;
import ru.mousecray.mousecore.api.config.build.val.other.ConfigRegexBuilder;
import ru.mousecray.mousecore.api.config.build.val.vec3.ConfigBlockPosBuilder;
import ru.mousecray.mousecore.api.config.build.val.vec3.ConfigVector3dBuilder;
import ru.mousecray.mousecore.api.config.sect.ConfigSectBase;
import ru.mousecray.mousecore.api.config.utils.ConfigLang;
import ru.mousecray.mousecore.api.config.utils.ConfigSide;
import ru.mousecray.mousecore.api.config.val.ConfigVal;
import ru.mousecray.mousecore.api.customtype.CustomType;
import ru.mousecray.mousecore.api.customtype.type.IValType;
import ru.mousecray.mousecore.api.customtype.values.collection.SimpleMatrixType;
import ru.mousecray.mousecore.api.customtype.values.collection.SimpleTupleType;
import ru.mousecray.mousecore.api.log.ConsoleColor;
import ru.mousecray.mousecore.api.log.LogPrefixes;
import ru.mousecray.mousecore.core.config.build.MouseConfigBuilderImpl;
import ru.mousecray.mousecore.core.config.build.val.ConfigListBuilderImpl;
import ru.mousecray.mousecore.core.config.build.val.ConfigPlusMinusBuilderImpl;
import ru.mousecray.mousecore.core.config.build.val.ConfigStringBuilderImpl;
import ru.mousecray.mousecore.core.config.build.val.ConfigValueBuilder;
import ru.mousecray.mousecore.core.config.build.val.container.*;
import ru.mousecray.mousecore.core.config.build.val.minecraft.*;
import ru.mousecray.mousecore.core.config.build.val.number.*;
import ru.mousecray.mousecore.core.config.build.val.other.ConfigColorBuilderImpl;
import ru.mousecray.mousecore.core.config.build.val.other.ConfigEnumBuilderImpl;
import ru.mousecray.mousecore.core.config.build.val.other.ConfigExpressionBuilderImpl;
import ru.mousecray.mousecore.core.config.build.val.other.ConfigRegexBuilderImpl;
import ru.mousecray.mousecore.core.config.build.val.vec3.ConfigBlockPosBuilderImpl;
import ru.mousecray.mousecore.core.config.build.val.vec3.ConfigVector3dBuilderImpl;
import ru.mousecray.mousecore.core.config.par.ConfigParImpl;
import ru.mousecray.mousecore.core.config.val.ConfigValImpl;

import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import java.util.List;
import java.util.Objects;

@MethodReturnsNonnullByDefault
@ParametersAreNonnullByDefault
public final class ConfigParameterBuilderImpl extends AbstractConfigChildBuilderImpl implements ConfigParameterBuilder {
    private ConfigValImpl value;

    private ConfigParameterBuilderImpl(MouseConfigBuilderImpl configBuilder, String path, DisplayName name) {
        super(configBuilder, path, name);
    }

    public static ConfigParameterBuilderImpl create(MouseConfigBuilderImpl configBuilder, DisplayName name, String path) {
        return new ConfigParameterBuilderImpl(
                Objects.requireNonNull(configBuilder),
                Objects.requireNonNull(path),
                Objects.requireNonNull(name)
        );
    }

    @Override
    public ConfigParameterBuilderImpl setCommentKey(String key) {
        super.setCommentKey(key);
        return this;
    }

    @Override
    public ConfigParameterBuilderImpl setDisplayNameKey(String key) {
        super.setDisplayNameKey(key);
        return this;
    }

    @Override
    public ConfigParameterBuilderImpl setComment(@Nullable String comment) {
        super.setComment(comment);
        return this;
    }

    @Override
    public ConfigParameterBuilderImpl setComment(ConfigLang lang, String comment) {
        super.setComment(lang, comment);
        return this;
    }

    @Override
    public ConfigParameterBuilderImpl setDisplayName(String displayName) {
        super.setDisplayName(displayName);
        return this;
    }

    @Override
    public ConfigParameterBuilderImpl setDisplayName(ConfigLang lang, String name) {
        super.setDisplayName(lang, name);
        return this;
    }

    @Override
    public ConfigParameterBuilderImpl setCanBeDisabled() {
        canBeDisabled = true;
        return this;
    }

    @Override
    public ConfigPlusMinusBuilder<ConfigParameterBuilder> createPlusMinus() { return ConfigPlusMinusBuilderImpl.create(this, this::setValue); }
    @Override
    public ConfigIntegralBuilder<ConfigParameterBuilder> createInteger() { return ConfigIntegralBuilderImpl.create(this, this::setValue); }
    @Override
    public ConfigDecimalBuilder<ConfigParameterBuilder> createDecimal() { return ConfigDecimalBuilderImpl.create(this, this::setValue); }
    @Override
    public ConfigRandomQuantityBuilder<ConfigParameterBuilder> createRandomQuantity() { return ConfigRandomQuantityBuilderImpl.create(this, this::setValue); }
    @Override
    public ConfigPercentBuilder<ConfigParameterBuilder> createPercent() { return ConfigPercentBuilderImpl.create(this, this::setValue); }
    @Override
    public ConfigStringBuilder<ConfigParameterBuilder> createString() { return ConfigStringBuilderImpl.create(this, this::setValue); }

    @Override
    public ConfigListBuilder<ConfigParameterBuilder> createList() { return ConfigListBuilderImpl.create(this, this::setValue); }

    @Override
    public ConfigRangeBuilder<ConfigParameterBuilder> createRange() { return ConfigRangeBuilderImpl.create(this, this::setValue); }
    @Override
    public ConfigTimeBuilder<ConfigParameterBuilder> createTime() { return ConfigTimeBuilderImpl.create(this, this::setValue); }
    @Override
    public ConfigVector3dBuilder<ConfigParameterBuilder> createVector3d() { return ConfigVector3dBuilderImpl.create(this, this::setValue); }
    @Override
    public ConfigBlockPosBuilder<ConfigParameterBuilder> createBlockPos() { return ConfigBlockPosBuilderImpl.create(this, this::setValue); }

    @Override public <E extends Enum<E>> ConfigEnumBuilder<E, ConfigParameterBuilder> createEnum(Class<E> enumClass) {
        return ConfigEnumBuilderImpl.create(this, enumClass, this::setValue);
    }

    @Override public ConfigColorBuilder<ConfigParameterBuilder> createColor() { return ConfigColorBuilderImpl.create(this, this::setValue); }
    @Override
    public ConfigRegexBuilder<ConfigParameterBuilder> createRegex() { return ConfigRegexBuilderImpl.create(this, this::setValue); }
    @Override
    public ConfigExpressionBuilder<ConfigParameterBuilder> createExpression() { return ConfigExpressionBuilderImpl.create(this, this::setValue); }

    @Override
    public ConfigBlockBuilder<ConfigParameterBuilder> createBlock() { return ConfigBlockBuilderImpl.create(this, this::setValue); }
    @Override public ConfigItemBuilder<ConfigParameterBuilder> createItem() { return ConfigItemBuilderImpl.create(this, this::setValue); }
    @Override
    public ConfigItemStackBuilder<ConfigParameterBuilder> createItemStack() { return ConfigItemStackBuilderImpl.create(this, this::setValue); }
    @Override
    public ConfigTagBuilder<ConfigParameterBuilder> createTag(IValType target) { return ConfigTagBuilderImpl.create(this, target, this::setValue); }
    @Override
    public ConfigEntityBuilder<ConfigParameterBuilder> createEntity() { return ConfigEntityBuilderImpl.create(this, this::setValue); }
    @Override
    public ConfigDimensionBuilder<ConfigParameterBuilder> createDimension() { return ConfigDimensionBuilderImpl.create(this, this::setValue); }
    @Override
    public ConfigBiomeBuilder<ConfigParameterBuilder> createBiome() { return ConfigBiomeBuilderImpl.create(this, this::setValue); }
    @Override
    public ConfigEffectBuilder<ConfigParameterBuilder> createEffect() { return ConfigEffectBuilderImpl.create(this, this::setValue); }
    @Override
    public ConfigEnchantmentBuilder<ConfigParameterBuilder> createEnchantment() { return ConfigEnchantmentBuilderImpl.create(this, this::setValue); }
    @Override
    public ConfigParticleBuilder<ConfigParameterBuilder> createParticle() { return ConfigParticleBuilderImpl.create(this, this::setValue); }
    @Override
    public ConfigSoundBuilder<ConfigParameterBuilder> createSound() { return ConfigSoundBuilderImpl.create(this, this::setValue); }

    @Override public ConfigNBTBuilder<ConfigParameterBuilder> createNBT() { return ConfigNBTBuilderImpl.create(this, this::setValue); }

    @Override public ConfigTupleBuilder<ConfigParameterBuilder> createTuple(List<IValType> schema, SimpleTupleType def, SimpleTupleType dis) {
        return ConfigTupleBuilderImpl.create(this, schema, def, dis, this::setValue);
    }

    @Override
    public <K extends CustomType<?>, V extends CustomType<?>> ConfigMapBuilder<K, V, ConfigParameterBuilder> createMap(IValType keyType, IValType valueType) {
        return ConfigMapBuilderImpl.create(this, keyType, valueType, this::setValue);
    }

    @Override public ConfigTableBuilder<ConfigParameterBuilder> createTable(List<IValType> schema) {
        return ConfigTableBuilderImpl.create(this, schema, this::setValue);
    }

    @Override public ConfigMatrixBuilder<ConfigParameterBuilder> createMatrix(List<IValType> schema, SimpleMatrixType def, SimpleMatrixType dis) {
        return ConfigMatrixBuilderImpl.create(this, schema, def, dis, this::setValue);
    }

    @SuppressWarnings("unchecked")
    @Override
    public <T2 extends IConfigValueBuilder<?, ? extends ConfigParameterBuilder>> T2 createValue(T2 builder) {
        Objects.requireNonNull(builder);
        if (builder instanceof ConfigValueBuilder<?, ?> coreBuilder) {
            ((ConfigValueBuilder<?, ConfigParameterBuilderImpl>) coreBuilder).parBuilder = this;
            ((ConfigValueBuilder<?, ConfigParameterBuilderImpl>) coreBuilder).onComplete = this::setValue;
        }
        return builder;
    }

    @Override
    public ConfigParameterBuilderImpl setSide(@Nullable ConfigSide side) {
        super.setSide(side);
        return this;
    }

    @Override
    public ConfigParameterBuilderImpl markDeprecated() {
        super.markDeprecated();
        return this;
    }

    @Override
    public ConfigParameterBuilderImpl markUnused() {
        super.markUnused();
        return this;
    }

    @Override
    public ConfigParameterBuilderImpl markExperimental() {
        super.markExperimental();
        return this;
    }

    public void setValue(ConfigVal value) {
        Objects.requireNonNull(value);
        if (this.value != null && configBuilder.logger != null) {
            configBuilder.logger.atWarn()
                    .withPrefix(LogPrefixes.CONFIG)
                    .withStyle(ConsoleColor.YELLOW_BG)
                    .log("ConfigValue '{0}' in ConfigParameter '{1}' was overwritten by ConfigValue '{2}' " +
                            "It ConstraintImpl will be skipped", this.value, getFullName(), value
                    );
        }
        this.value = (ConfigValImpl<?>) value;
    }

    @Override
    public ConfigParameterBuilderImpl setThreadSafe() {
        super.setThreadSafe();
        return this;
    }

    @Override public MouseConfigBuilderImpl buildParameter() {
        if (value == null) throw new IllegalStateException("ConfigParameter '" + getFullName() + "' doesn't contain a value");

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
                                        .log("Parent section of ConfigParameter '{0}' has 'canBeDisabled={1}'. Parameter updated to match",
                                                getFullName(), canBeDisabled);
                            }
                        }
                        break;
                    }
                }
            }
        }

        ConfigParImpl<?> par = new ConfigParImpl<>(name, canBeDisabled, value, comment);
        applyMetadata(par);
        configBuilder.putParameter(path, par);

        return configBuilder;
    }
}