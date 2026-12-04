/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.config.build.val;

import ru.mousecray.mousecore.api.config.build.par.AbstractConfigChildBuilder;
import ru.mousecray.mousecore.api.config.build.val.list.ConfigLogicalListBuilder;
import ru.mousecray.mousecore.api.config.build.val.list.ConfigNumberListBuilder;
import ru.mousecray.mousecore.api.config.build.val.list.ConfigOtherListBuilder;
import ru.mousecray.mousecore.api.config.build.val.list.ConfigVector3ListBuilder;
import ru.mousecray.mousecore.api.customtype.LogicalType;
import ru.mousecray.mousecore.api.customtype.NumberType;
import ru.mousecray.mousecore.api.customtype.OtherType;
import ru.mousecray.mousecore.api.customtype.type.IValType;
import ru.mousecray.mousecore.api.customtype.values.logic.PlusMinusType;
import ru.mousecray.mousecore.api.customtype.values.minecraft.*;
import ru.mousecray.mousecore.api.customtype.values.number.*;
import ru.mousecray.mousecore.api.customtype.values.other.*;
import ru.mousecray.mousecore.api.customtype.values.vec3.BlockPosType;
import ru.mousecray.mousecore.api.customtype.values.vec3.Vector3dType;

import java.util.function.Function;

public interface ConfigListBuilder<BUILDER extends AbstractConfigChildBuilder> {
    <T extends NumberType<?>> ConfigNumberListBuilder<T, BUILDER> setNumberType(IValType valType, Function<String, T> creator);
    <T extends LogicalType<?>> ConfigLogicalListBuilder<T, BUILDER> setLogicalType(IValType valType, Function<String, T> creator);
    <T extends OtherType<?>> ConfigOtherListBuilder<T, BUILDER> setOtherType(IValType valType, Function<String, T> creator);
    ConfigLogicalListBuilder<PlusMinusType, BUILDER> setPlusMinusType();
    ConfigNumberListBuilder<DecimalType, BUILDER> setDecimalType();
    ConfigNumberListBuilder<IntegralType, BUILDER> setIntegralType();
    ConfigNumberListBuilder<PercentType, BUILDER> setPercentType();
    ConfigNumberListBuilder<RandomQuantityType, BUILDER> setRandomQuantityType();
    ConfigNumberListBuilder<RangeType, BUILDER> setRangeType();
    ConfigNumberListBuilder<TimeType, BUILDER> setTimeType();
    ConfigVector3ListBuilder<DecimalType, Vector3dType, BUILDER> setVector3dType();
    ConfigVector3ListBuilder<IntegralType, BlockPosType, BUILDER> setBlockPosType();
    ConfigOtherListBuilder<StringType, BUILDER> setStringType();
    ConfigOtherListBuilder<ColorType, BUILDER> setColorType();
    ConfigOtherListBuilder<RegexType, BUILDER> setRegexType();
    ConfigOtherListBuilder<ExpressionType, BUILDER> setExpressionType();
    <E extends Enum<E>> ConfigOtherListBuilder<EnumType<E>, BUILDER> setEnumType(Class<E> enumClass);
    ConfigOtherListBuilder<MinecraftBlockType, BUILDER> setBlockType();
    ConfigOtherListBuilder<MinecraftItemType, BUILDER> setItemType();
    ConfigOtherListBuilder<MinecraftItemStackType, BUILDER> setItemStackType();
    ConfigOtherListBuilder<MinecraftEntityType, BUILDER> setEntityType();
    ConfigOtherListBuilder<MinecraftDimensionType, BUILDER> setDimensionType();
    ConfigOtherListBuilder<MinecraftBiomeType, BUILDER> setBiomeType();
    ConfigOtherListBuilder<MinecraftEffectType, BUILDER> setEffectType();
    ConfigOtherListBuilder<MinecraftEnchantmentType, BUILDER> setEnchantmentType();
    ConfigOtherListBuilder<MinecraftParticleType, BUILDER> setParticleType();
    ConfigOtherListBuilder<MinecraftSoundType, BUILDER> setSoundType();
    ConfigOtherListBuilder<MinecraftTagType, BUILDER> setTagType(IValType targetValType);
}