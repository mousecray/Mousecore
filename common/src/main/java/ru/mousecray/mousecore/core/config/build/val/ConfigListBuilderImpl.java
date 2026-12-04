package ru.mousecray.mousecore.core.config.build.val;

import ru.mousecray.mousecore.api.config.val.base.ConfigValSimpleList;
import ru.mousecray.mousecore.api.customtype.CustomType;
import ru.mousecray.mousecore.api.customtype.LogicalType;
import ru.mousecray.mousecore.api.customtype.NumberType;
import ru.mousecray.mousecore.api.customtype.OtherType;
import ru.mousecray.mousecore.api.customtype.type.IValType;
import ru.mousecray.mousecore.api.customtype.type.ValType;
import ru.mousecray.mousecore.api.customtype.values.logic.PlusMinusType;
import ru.mousecray.mousecore.api.customtype.values.minecraft.*;
import ru.mousecray.mousecore.api.customtype.values.number.*;
import ru.mousecray.mousecore.api.customtype.values.other.*;
import ru.mousecray.mousecore.api.customtype.values.vec3.BlockPosType;
import ru.mousecray.mousecore.api.customtype.values.vec3.Vector3dType;
import ru.mousecray.mousecore.core.config.build.par.AbstractConfigChildBuilderImpl;
import ru.mousecray.mousecore.core.config.build.val.list.ConfigLogicalListBuilderImpl;
import ru.mousecray.mousecore.core.config.build.val.list.ConfigNumberListBuilderImpl;
import ru.mousecray.mousecore.core.config.build.val.list.ConfigOtherListBuilderImpl;
import ru.mousecray.mousecore.core.config.build.val.list.ConfigVector3ListBuilderImpl;

import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Function;

public final class ConfigListBuilderImpl<BUILDER extends AbstractConfigChildBuilderImpl> {
    private final BUILDER                          parBuilder;
    private final Consumer<ConfigValSimpleList<?>> onComplete;

    private ConfigListBuilderImpl(BUILDER parBuilder, Consumer<ConfigValSimpleList<?>> onComplete) {
        this.parBuilder = parBuilder;
        this.onComplete = onComplete;
    }

    public static <BUILDER extends AbstractConfigChildBuilderImpl> ConfigListBuilderImpl<BUILDER> create(BUILDER parBuilder, Consumer<ConfigValSimpleList<?>> onComplete) {
        return new ConfigListBuilderImpl<>(Objects.requireNonNull(parBuilder), onComplete);
    }

    public <T extends NumberType<?>> ConfigNumberListBuilderImpl<T, BUILDER> setNumberType(IValType valType, Function<String, T> creator) {
        return ConfigNumberListBuilderImpl.create(parBuilder, valType, creator, onComplete);
    }

    public <T extends LogicalType<?>> ConfigLogicalListBuilderImpl<T, BUILDER> setLogicalType(IValType valType, Function<String, T> creator) {
        return ConfigLogicalListBuilderImpl.create(parBuilder, valType, creator, onComplete);
    }

    public <T extends OtherType<?>> ConfigOtherListBuilderImpl<T, BUILDER> setOtherType(IValType valType, Function<String, T> creator) {
        return ConfigOtherListBuilderImpl.create(parBuilder, valType, creator, onComplete);
    }

    public ConfigLogicalListBuilderImpl<PlusMinusType, BUILDER> setPlusMinusType() {
        return setLogicalType(ValType.PLUS_MINUS, str -> CustomType.parse(PlusMinusType.class, str));
    }

    public ConfigNumberListBuilderImpl<DecimalType, BUILDER> setDecimalType() {
        return setNumberType(ValType.DECIMAL, str -> CustomType.parse(DecimalType.class, str));
    }
    public ConfigNumberListBuilderImpl<IntegralType, BUILDER> setIntegralType() {
        return setNumberType(ValType.INTEGRAL, str -> CustomType.parse(IntegralType.class, str));
    }
    public ConfigNumberListBuilderImpl<PercentType, BUILDER> setPercentType() {
        return setNumberType(ValType.PERCENT, str -> CustomType.parse(PercentType.class, str));
    }
    public ConfigNumberListBuilderImpl<RandomQuantityType, BUILDER> setRandomQuantityType() {
        return setNumberType(ValType.RANDOM_QUANTITY, str -> CustomType.parse(RandomQuantityType.class, str));
    }
    public ConfigNumberListBuilderImpl<RangeType, BUILDER> setRangeType() {
        return setNumberType(ValType.RANGE, str -> CustomType.parse(RangeType.class, str));
    }
    public ConfigNumberListBuilderImpl<TimeType, BUILDER> setTimeType() {
        return setNumberType(ValType.TIME, str -> CustomType.parse(TimeType.class, str));
    }

    public ConfigVector3ListBuilderImpl<DecimalType, Vector3dType, BUILDER> setVector3dType() {
        return ConfigVector3ListBuilderImpl.create(parBuilder, ValType.VECTOR3D, str -> CustomType.parse(Vector3dType.class, str), Vector3dType::create, onComplete);
    }
    public ConfigVector3ListBuilderImpl<IntegralType, BlockPosType, BUILDER> setBlockPosType() {
        return ConfigVector3ListBuilderImpl.create(parBuilder, ValType.BLOCK_POS, str -> CustomType.parse(BlockPosType.class, str), BlockPosType::create, onComplete);
    }

    public ConfigOtherListBuilderImpl<StringType, BUILDER> setStringType() {
        return setOtherType(ValType.SIMPLE_STRING, str -> CustomType.parse(StringType.class, str));
    }
    public ConfigOtherListBuilderImpl<ColorType, BUILDER> setColorType() {
        return setOtherType(ValType.COLOR, str -> CustomType.parse(ColorType.class, str));
    }
    public ConfigOtherListBuilderImpl<RegexType, BUILDER> setRegexType() {
        return setOtherType(ValType.REGEX, str -> CustomType.parse(RegexType.class, str));
    }
    public ConfigOtherListBuilderImpl<ExpressionType, BUILDER> setExpressionType() {
        return setOtherType(ValType.EXPRESSION, str -> CustomType.parse(ExpressionType.class, str));
    }
    public <E extends Enum<E>> ConfigOtherListBuilderImpl<EnumType<E>, BUILDER> setEnumType(Class<E> enumClass) {
        return setOtherType(ValType.ENUM, str -> EnumType.parseEnum(enumClass, str));
    }

    public ConfigOtherListBuilderImpl<MinecraftBlockType, BUILDER> setBlockType() {
        return setOtherType(ValType.MINECRAFT_BLOCK, str -> CustomType.parse(MinecraftBlockType.class, str));
    }
    public ConfigOtherListBuilderImpl<MinecraftItemType, BUILDER> setItemType() {
        return setOtherType(ValType.MINECRAFT_ITEM, str -> CustomType.parse(MinecraftItemType.class, str));
    }
    public ConfigOtherListBuilderImpl<MinecraftItemStackType, BUILDER> setItemStackType() {
        return setOtherType(ValType.MINECRAFT_ITEM_STACK, str -> CustomType.parse(MinecraftItemStackType.class, str));
    }
    public ConfigOtherListBuilderImpl<MinecraftEntityType, BUILDER> setEntityType() {
        return setOtherType(ValType.MINECRAFT_ENTITY, str -> CustomType.parse(MinecraftEntityType.class, str));
    }
    public ConfigOtherListBuilderImpl<MinecraftDimensionType, BUILDER> setDimensionType() {
        return setOtherType(ValType.MINECRAFT_DIMENSION, str -> CustomType.parse(MinecraftDimensionType.class, str));
    }
    public ConfigOtherListBuilderImpl<MinecraftBiomeType, BUILDER> setBiomeType() {
        return setOtherType(ValType.MINECRAFT_BIOME, str -> CustomType.parse(MinecraftBiomeType.class, str));
    }
    public ConfigOtherListBuilderImpl<MinecraftEffectType, BUILDER> setEffectType() {
        return setOtherType(ValType.MINECRAFT_EFFECT, str -> CustomType.parse(MinecraftEffectType.class, str));
    }
    public ConfigOtherListBuilderImpl<MinecraftEnchantmentType, BUILDER> setEnchantmentType() {
        return setOtherType(ValType.MINECRAFT_ENCHANTMENT, str -> CustomType.parse(MinecraftEnchantmentType.class, str));
    }
    public ConfigOtherListBuilderImpl<MinecraftParticleType, BUILDER> setParticleType() {
        return setOtherType(ValType.MINECRAFT_PARTICLE, str -> CustomType.parse(MinecraftParticleType.class, str));
    }
    public ConfigOtherListBuilderImpl<MinecraftSoundType, BUILDER> setSoundType() {
        return setOtherType(ValType.MINECRAFT_SOUND, str -> CustomType.parse(MinecraftSoundType.class, str));
    }
    public ConfigOtherListBuilderImpl<MinecraftTagType, BUILDER> setTagType(IValType targetValType) {
        return setOtherType(ValType.MINECRAFT_TAG, str -> MinecraftTagType.parse(str, targetValType));
    }
}