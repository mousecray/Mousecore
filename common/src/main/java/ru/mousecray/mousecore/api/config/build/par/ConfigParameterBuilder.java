/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.config.build.par;

import ru.mousecray.mousecore.api.config.build.IConfigListOwnerBuilder;
import ru.mousecray.mousecore.api.config.build.MouseConfigBuilder;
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
import ru.mousecray.mousecore.api.config.utils.ConfigLang;
import ru.mousecray.mousecore.api.config.utils.ConfigSide;
import ru.mousecray.mousecore.api.customtype.CustomType;
import ru.mousecray.mousecore.api.customtype.type.IValType;
import ru.mousecray.mousecore.api.customtype.values.collection.SimpleMatrixType;
import ru.mousecray.mousecore.api.customtype.values.collection.SimpleTupleType;

import javax.annotation.Nullable;
import java.util.List;

public interface ConfigParameterBuilder extends AbstractConfigChildBuilder, IConfigListOwnerBuilder {
    ConfigPlusMinusBuilder<ConfigParameterBuilder> createPlusMinus();
    ConfigIntegralBuilder<ConfigParameterBuilder> createInteger();
    ConfigDecimalBuilder<ConfigParameterBuilder> createDecimal();
    ConfigRandomQuantityBuilder<ConfigParameterBuilder> createRandomQuantity();
    ConfigPercentBuilder<ConfigParameterBuilder> createPercent();
    ConfigStringBuilder<ConfigParameterBuilder> createString();
    ConfigListBuilder<ConfigParameterBuilder> createList();
    ConfigRangeBuilder<ConfigParameterBuilder> createRange();
    ConfigTimeBuilder<ConfigParameterBuilder> createTime();
    ConfigVector3dBuilder<ConfigParameterBuilder> createVector3d();
    ConfigBlockPosBuilder<ConfigParameterBuilder> createBlockPos();
    <E extends Enum<E>> ConfigEnumBuilder<E, ConfigParameterBuilder> createEnum(Class<E> enumClass);
    ConfigColorBuilder<ConfigParameterBuilder> createColor();
    ConfigRegexBuilder<ConfigParameterBuilder> createRegex();
    ConfigExpressionBuilder<ConfigParameterBuilder> createExpression();
    ConfigBlockBuilder<ConfigParameterBuilder> createBlock();
    ConfigItemBuilder<ConfigParameterBuilder> createItem();
    ConfigItemStackBuilder<ConfigParameterBuilder> createItemStack();
    ConfigTagBuilder<ConfigParameterBuilder> createTag(IValType target);
    ConfigEntityBuilder<ConfigParameterBuilder> createEntity();
    ConfigDimensionBuilder<ConfigParameterBuilder> createDimension();
    ConfigBiomeBuilder<ConfigParameterBuilder> createBiome();
    ConfigEffectBuilder<ConfigParameterBuilder> createEffect();
    ConfigEnchantmentBuilder<ConfigParameterBuilder> createEnchantment();
    ConfigParticleBuilder<ConfigParameterBuilder> createParticle();
    ConfigSoundBuilder<ConfigParameterBuilder> createSound();
    ConfigNBTBuilder<ConfigParameterBuilder> createNBT();
    ConfigTupleBuilder<ConfigParameterBuilder> createTuple(List<IValType> schema, SimpleTupleType def, SimpleTupleType dis);
    <K extends CustomType<?>, V extends CustomType<?>> ConfigMapBuilder<K, V, ConfigParameterBuilder> createMap(IValType keyType, IValType valueType);
    ConfigTableBuilder<ConfigParameterBuilder> createTable(List<IValType> schema);
    ConfigMatrixBuilder<ConfigParameterBuilder> createMatrix(List<IValType> schema, SimpleMatrixType def, SimpleMatrixType dis);
    <T2 extends IConfigValueBuilder<?, ? extends ConfigParameterBuilder>> T2 createValue(T2 builder);
    MouseConfigBuilder buildParameter();

    @Override ConfigParameterBuilder setComment(@Nullable String comment);
    @Override ConfigParameterBuilder setComment(ConfigLang lang, String comment);
    @Override ConfigParameterBuilder setCommentKey(String translationKey);
    @Override ConfigParameterBuilder setDisplayName(String displayName);
    @Override ConfigParameterBuilder setDisplayName(ConfigLang lang, String displayName);
    @Override ConfigParameterBuilder setDisplayNameKey(String translationKey);
    @Override ConfigParameterBuilder setCanBeDisabled();
    @Override ConfigParameterBuilder setSide(@Nullable ConfigSide side);
    @Override ConfigParameterBuilder markDeprecated();
    @Override ConfigParameterBuilder markUnused();
    @Override ConfigParameterBuilder markExperimental();
    @Override ConfigParameterBuilder setThreadSafe();
}