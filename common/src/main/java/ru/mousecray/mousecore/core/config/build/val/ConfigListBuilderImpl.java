package ru.mousecray.mousecore.core.config.build.val;

import ru.mousecray.mousecore.api.config.build.par.AbstractConfigChildBuilder;
import ru.mousecray.mousecore.api.config.build.val.ConfigListBuilder;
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
import ru.mousecray.mousecore.core.config.build.val.list.ConfigLogicalListBuilderImpl;
import ru.mousecray.mousecore.core.config.build.val.list.ConfigNumberListBuilderImpl;
import ru.mousecray.mousecore.core.config.build.val.list.ConfigOtherListBuilderImpl;
import ru.mousecray.mousecore.core.config.build.val.list.ConfigVector3ListBuilderImpl;

import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Function;

public final class ConfigListBuilderImpl<BUILDER extends AbstractConfigChildBuilder> implements ConfigListBuilder<BUILDER> {
    private final BUILDER                          parBuilder;
    private final Consumer<ConfigValSimpleList<?>> onComplete;

    private ConfigListBuilderImpl(BUILDER parBuilder, Consumer<ConfigValSimpleList<?>> onComplete) {
        this.parBuilder = parBuilder;
        this.onComplete = onComplete;
    }

    public static <BUILDER extends AbstractConfigChildBuilder> ConfigListBuilderImpl<BUILDER> create(BUILDER parBuilder, Consumer<ConfigValSimpleList<?>> onComplete) {
        return new ConfigListBuilderImpl<>(Objects.requireNonNull(parBuilder), onComplete);
    }

    @Override public <T extends NumberType<?>> ConfigNumberListBuilderImpl<T, BUILDER> setNumberType(IValType valType, Function<String, T> creator) {
        return ConfigNumberListBuilderImpl.create(parBuilder, valType, creator, onComplete);
    }

    @Override public <T extends LogicalType<?>> ConfigLogicalListBuilderImpl<T, BUILDER> setLogicalType(IValType valType, Function<String, T> creator) {
        return ConfigLogicalListBuilderImpl.create(parBuilder, valType, creator, onComplete);
    }

    @Override public <T extends OtherType<?>> ConfigOtherListBuilderImpl<T, BUILDER> setOtherType(IValType valType, Function<String, T> creator) {
        return ConfigOtherListBuilderImpl.create(parBuilder, valType, creator, onComplete);
    }

    @Override public ConfigLogicalListBuilderImpl<PlusMinusType, BUILDER> setPlusMinusType() {
        return setLogicalType(ValType.PLUS_MINUS, str -> CustomType.parse(PlusMinusType.class, str));
    }

    @Override public ConfigNumberListBuilderImpl<DecimalType, BUILDER> setDecimalType() {
        return setNumberType(ValType.DECIMAL, str -> CustomType.parse(DecimalType.class, str));
    }
    @Override public ConfigNumberListBuilderImpl<IntegralType, BUILDER> setIntegralType() {
        return setNumberType(ValType.INTEGRAL, str -> CustomType.parse(IntegralType.class, str));
    }
    @Override public ConfigNumberListBuilderImpl<PercentType, BUILDER> setPercentType() {
        return setNumberType(ValType.PERCENT, str -> CustomType.parse(PercentType.class, str));
    }
    @Override public ConfigNumberListBuilderImpl<RandomQuantityType, BUILDER> setRandomQuantityType() {
        return setNumberType(ValType.RANDOM_QUANTITY, str -> CustomType.parse(RandomQuantityType.class, str));
    }
    @Override public ConfigNumberListBuilderImpl<RangeType, BUILDER> setRangeType() {
        return setNumberType(ValType.RANGE, str -> CustomType.parse(RangeType.class, str));
    }
    @Override public ConfigNumberListBuilderImpl<TimeType, BUILDER> setTimeType() {
        return setNumberType(ValType.TIME, str -> CustomType.parse(TimeType.class, str));
    }

    /*DO NOT REMOVE TYPE ARGUMENTS FROM .create - javac can't determine correct method overload*/
    @SuppressWarnings("RedundantTypeArguments") @Override
    public ConfigVector3ListBuilderImpl<DecimalType, Vector3dType, BUILDER> setVector3dType() {
        return ConfigVector3ListBuilderImpl.<DecimalType, Vector3dType, BUILDER>create(
                parBuilder, ValType.VECTOR3D, Vector3dType::parse, Vector3dType::create, onComplete
        );
    }

    /*DO NOT REMOVE TYPE ARGUMENTS FROM .create - javac can't determine correct method overload*/
    @SuppressWarnings("RedundantTypeArguments") @Override
    public ConfigVector3ListBuilderImpl<IntegralType, BlockPosType, BUILDER> setBlockPosType() {
        return ConfigVector3ListBuilderImpl.<IntegralType, BlockPosType, BUILDER>create(
                parBuilder, ValType.BLOCK_POS, BlockPosType::parse, BlockPosType::create, onComplete
        );
    }

    @Override public ConfigOtherListBuilderImpl<StringType, BUILDER> setStringType() {
        return setOtherType(ValType.SIMPLE_STRING, str -> CustomType.parse(StringType.class, str));
    }
    @Override public ConfigOtherListBuilderImpl<ColorType, BUILDER> setColorType() {
        return setOtherType(ValType.COLOR, str -> CustomType.parse(ColorType.class, str));
    }
    @Override public ConfigOtherListBuilderImpl<RegexType, BUILDER> setRegexType() {
        return setOtherType(ValType.REGEX, str -> CustomType.parse(RegexType.class, str));
    }
    @Override public ConfigOtherListBuilderImpl<ExpressionType, BUILDER> setExpressionType() {
        return setOtherType(ValType.EXPRESSION, str -> CustomType.parse(ExpressionType.class, str));
    }
    @Override public <E extends Enum<E>> ConfigOtherListBuilderImpl<EnumType<E>, BUILDER> setEnumType(Class<E> enumClass) {
        return setOtherType(ValType.ENUM, str -> EnumType.parseEnum(enumClass, str));
    }

    @Override public ConfigOtherListBuilderImpl<MinecraftBlockType, BUILDER> setBlockType() {
        return setOtherType(ValType.MINECRAFT_BLOCK, str -> CustomType.parse(MinecraftBlockType.class, str));
    }
    @Override public ConfigOtherListBuilderImpl<MinecraftItemType, BUILDER> setItemType() {
        return setOtherType(ValType.MINECRAFT_ITEM, str -> CustomType.parse(MinecraftItemType.class, str));
    }
    @Override public ConfigOtherListBuilderImpl<MinecraftItemStackType, BUILDER> setItemStackType() {
        return setOtherType(ValType.MINECRAFT_ITEM_STACK, str -> CustomType.parse(MinecraftItemStackType.class, str));
    }
    @Override public ConfigOtherListBuilderImpl<MinecraftEntityType, BUILDER> setEntityType() {
        return setOtherType(ValType.MINECRAFT_ENTITY, str -> CustomType.parse(MinecraftEntityType.class, str));
    }
    @Override public ConfigOtherListBuilderImpl<MinecraftDimensionType, BUILDER> setDimensionType() {
        return setOtherType(ValType.MINECRAFT_DIMENSION, str -> CustomType.parse(MinecraftDimensionType.class, str));
    }
    @Override public ConfigOtherListBuilderImpl<MinecraftBiomeType, BUILDER> setBiomeType() {
        return setOtherType(ValType.MINECRAFT_BIOME, str -> CustomType.parse(MinecraftBiomeType.class, str));
    }
    @Override public ConfigOtherListBuilderImpl<MinecraftEffectType, BUILDER> setEffectType() {
        return setOtherType(ValType.MINECRAFT_EFFECT, str -> CustomType.parse(MinecraftEffectType.class, str));
    }
    @Override public ConfigOtherListBuilderImpl<MinecraftEnchantmentType, BUILDER> setEnchantmentType() {
        return setOtherType(ValType.MINECRAFT_ENCHANTMENT, str -> CustomType.parse(MinecraftEnchantmentType.class, str));
    }
    @Override public ConfigOtherListBuilderImpl<MinecraftParticleType, BUILDER> setParticleType() {
        return setOtherType(ValType.MINECRAFT_PARTICLE, str -> CustomType.parse(MinecraftParticleType.class, str));
    }
    @Override public ConfigOtherListBuilderImpl<MinecraftSoundType, BUILDER> setSoundType() {
        return setOtherType(ValType.MINECRAFT_SOUND, str -> CustomType.parse(MinecraftSoundType.class, str));
    }
    @Override public ConfigOtherListBuilderImpl<MinecraftTagType, BUILDER> setTagType(IValType targetValType) {
        return setOtherType(ValType.MINECRAFT_TAG, str -> MinecraftTagType.parse(str, targetValType));
    }
}