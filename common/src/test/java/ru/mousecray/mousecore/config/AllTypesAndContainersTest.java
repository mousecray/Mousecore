/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.config;

import net.minecraft.nbt.CompoundTag;
import ru.mousecray.mousecore.api.config.build.par.ConfigParameterBuilder;
import ru.mousecray.mousecore.api.config.build.val.IConfigValueBuilder;
import ru.mousecray.mousecore.api.config.io.ConfigIOResultType;
import ru.mousecray.mousecore.api.config.utils.ConfigLang;
import ru.mousecray.mousecore.api.config.val.number.ConfigValDecimal;
import ru.mousecray.mousecore.api.customtype.type.IValType;
import ru.mousecray.mousecore.api.customtype.type.ValType;
import ru.mousecray.mousecore.api.customtype.values.collection.*;
import ru.mousecray.mousecore.api.customtype.values.logic.PlusMinusType;
import ru.mousecray.mousecore.api.customtype.values.minecraft.*;
import ru.mousecray.mousecore.api.customtype.values.number.*;
import ru.mousecray.mousecore.api.customtype.values.other.*;
import ru.mousecray.mousecore.api.customtype.values.vec3.BlockPosType;
import ru.mousecray.mousecore.api.customtype.values.vec3.Vector3dType;
import ru.mousecray.mousecore.api.error.IncorrectOperationException;
import ru.mousecray.mousecore.api.error.ValueFormatException;
import ru.mousecray.mousecore.core.config.MouseConfigImpl;
import ru.mousecray.mousecore.core.config.build.MouseConfigBuilderImpl;
import ru.mousecray.mousecore.core.config.val.number.ConfigValDecimalImpl;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static ru.mousecray.mousecore.config.TestHarness.*;

@SuppressWarnings({ "ResultOfMethodCallIgnored", "DataFlowIssue", "unchecked" })
public final class AllTypesAndContainersTest {

    public enum Mode {ALPHA, BETA, GAMMA}

    private static final String NAME = "all_types_test";

    public static void run() throws Exception {
        ensureBootstrap();

        File mocFile = new File(TEST_DIR, NAME + ".moc");
        if (mocFile.exists()) mocFile.delete();

        section("Build-time range validation checks", AllTypesAndContainersTest::verifyBuilderValidation);

        MouseConfigImpl cfg1 = buildFullTypesConfig();
        MouseConfigImpl cfg2 = buildFullTypesConfig();

        section("Save & Reload .moc file", () -> {
            assertEquals(ConfigIOResultType.SUCCESS, cfg1.saveInternal(false).getType(), "Save all types failed");
            assertTrue(mocFile.exists(), ".moc must be created");

            String content = Files.readString(mocFile.toPath(), StandardCharsets.UTF_8);
            assertTrue(content.contains("⚑"), "Header schema missing");
            assertTrue(content.contains("🌏"), "Header lang missing");

            assertEquals(ConfigIOResultType.SUCCESS, cfg2.loadInternal().getType(), "Load all types failed");
        });

        section("Reloaded: Primitives, Numbers, Range, Time, Vector3", () -> {
            assertTrue(cfg2.getBooleanVal("primitives.flag").isTrue(), "PlusMinus mismatch");
            assertEquals(42, cfg2.getIntegerVal("primitives.int_val").getInt(), "Integral mismatch");
            assertClose(3.14, cfg2.getDecimalVal("primitives.dec_val").getDouble(), 1e-6, "Decimal mismatch");
            assertClose(75.5, cfg2.getPercentVal("primitives.pct_val").getDouble(), 1e-6, "Percent mismatch");
            assertEquals(2, cfg2.getRandomQuantityVal("primitives.rq_val").getValue().getMin().asInt(), "RandomQty min mismatch");
            assertEquals(5, cfg2.getRandomQuantityVal("primitives.rq_val").getValue().getMax().asInt(), "RandomQty max mismatch");
            assertTrue(cfg2.getRandomQuantityVal("primitives.rq_val").getValue().roll() >= 0, "RandomQty roll failed");

            var rng = cfg2.getRangeVal("primitives.rng_val");
            assertClose(12.0, rng.getMinDouble(), 1e-6, "Range min mismatch");
            assertClose(25.0, rng.getMaxDouble(), 1e-6, "Range max mismatch");
            assertTrue(rng.contains(18.0), "Range contains failed");
            assertFalse(rng.contains(5.0), "Range should not contain 5");
            assertEquals(2400L, cfg2.getTimeVal("primitives.time_val").getTicks(), "Time 2m = 2400t mismatch");
            assertClose(120.0, cfg2.getTimeVal("primitives.time_val").getSeconds(), 1e-6, "Time seconds mismatch");

            var v3 = cfg2.getVector3dVal("primitives.vec3_val");
            assertClose(1.5, v3.getDoubleX(), 1e-6, "Vec3 X mismatch");
            assertClose(5.0, v3.getDoubleY(), 1e-6, "Vec3 Y mismatch");
            assertClose(8.5, v3.getDoubleZ(), 1e-6, "Vec3 Z mismatch");
            var bp = cfg2.getBlockPosVal("primitives.pos_val");
            assertEquals(10, bp.getIntX(), "BlockPos X mismatch");
            assertEquals(64, bp.getIntY(), "BlockPos Y mismatch");
            assertEquals(-5, bp.getIntZ(), "BlockPos Z mismatch");
        });

        section("Reloaded: Other Types (String, Enum, Color, Regex, Expression, Custom)", () -> {
            assertEquals("Hello\n\n#HashLine\nWorld", cfg2.getStringVal("other.str_multi").getString(), "Multiline String mismatch");
            assertEquals("", cfg2.getStringVal("other.str_empty").getString(), "Empty String mismatch");
            assertEquals(Mode.BETA, cfg2.<Mode>getEnumVal("other.enum_val").getEnum(), "Enum mismatch");
            assertEquals(0xFF336699, cfg2.getColorVal("other.color_val").getArgb(), "Color ARGB mismatch");
            assertTrue(cfg2.getRegexVal("other.regex_val").matches("item_42"), "Regex match failed");
            assertFalse(cfg2.getRegexVal("other.regex_val").matches("block_42"), "Regex non-match failed");
            assertClose(25.0, cfg2.getExpressionVal("other.expr_val").evaluateDouble(Map.of("x", 10.0, "y", 5.0)), 1e-6, "Expression eval failed");
            assertThrows(ValueFormatException.class,
                    () -> cfg2.getExpressionVal("other.expr_val").setExpression("{x} + {unknown_var}"),
                    "Disallowed expression variable should throw");
            assertClose(7.7, cfg2.getDecimalVal("other.custom_builder_val").getDouble(), 1e-6, "Custom ConfigValueBuilder value mismatch");
        });

        section("Reloaded: Minecraft Types (all 11)", () -> {
            assertEquals("stone", cfg2.getBlockVal("mc.block").getName(), "MC Block mismatch");
            assertEquals("diamond", cfg2.getItemVal("mc.item").getName(), "MC Item mismatch");
            assertEquals("diamond_sword", cfg2.getItemStackVal("mc.item_stack").getItem().getName(), "MC ItemStack item mismatch");
            assertTrue(cfg2.getItemStackVal("mc.item_stack").hasNbt(), "MC ItemStack NBT should be present");
            assertEquals("logs", cfg2.getTagVal("mc.tag").getPath(), "MC Tag mismatch");
            assertEquals("zombie", cfg2.getEntityVal("mc.entity").getName(), "MC Entity mismatch");
            assertEquals("the_nether", cfg2.getDimensionVal("mc.dimension").getName(), "MC Dimension mismatch");
            assertEquals("plains", cfg2.getBiomeVal("mc.biome").getName(), "MC Biome mismatch");
            assertEquals("strength", cfg2.getEffectVal("mc.effect").getName(), "MC Effect mismatch");
            assertEquals("sharpness", cfg2.getEnchantmentVal("mc.enchant").getName(), "MC Enchantment mismatch");
            assertEquals("flame", cfg2.getParticleVal("mc.particle").getName(), "MC Particle mismatch");
            assertEquals("entity.player.levelup", cfg2.getSoundVal("mc.sound").getName(), "MC Sound mismatch");
        });

        section("Reloaded: Containers (NBT, Tuple, Map, Table, Matrix)", () -> {
            assertEquals(42, cfg2.getNBTVal("containers.nbt_val").getCompoundTag().getInt("power"), "NBT int mismatch");
            assertEquals("nested", cfg2.getNBTVal("containers.nbt_val").getCompoundTag().getCompound("sub").getString("tag"), "Nested NBT mismatch");
            assertEquals(0, cfg2.getNBTVal("containers.nbt_empty").getCompoundTag().size(), "Empty NBT mismatch");

            assertEquals("sword", cfg2.getTupleVal("containers.tuple_val").getElements().get(0).asOtherType().getValue(), "Tuple[0] mismatch");
            assertEquals(3L, cfg2.getTupleVal("containers.tuple_val").getElements().get(1).asNumberType().asLong(), "Tuple[1] mismatch");

            assertEquals(0, cfg2.<StringType, IntegralType>getMapVal("containers.map_empty").getMap().size(), "Empty map mismatch");
            assertEquals(2, cfg2.<StringType, IntegralType>getMapVal("containers.map_inline").getMap().size(), "Inline map mismatch");
            assertEquals(4, cfg2.<StringType, IntegralType>getMapVal("containers.map_multi").getMap().size(), "Multiline map mismatch");
            assertEquals(40L, cfg2.<StringType, IntegralType>getMapVal("containers.map_multi").getMap().get(StringType.create("d")).asLong(), "Multiline map entry mismatch");

            assertEquals(0, cfg2.getTableVal("containers.table_empty").getRows().size(), "Empty table mismatch");
            assertEquals(1, cfg2.getTableVal("containers.table_inline").getRows().size(), "Inline table mismatch");
            assertEquals(3, cfg2.getTableVal("containers.table_multi").getRows().size(), "Multiline table mismatch");
            assertClose(99.5, cfg2.getTableVal("containers.table_multi").getRows().get(2).get(1, DecimalType.class).asDouble(), 1e-6, "Multiline table cell mismatch");

            assertClose(-2.0, cfg2.getMatrixVal("containers.matrix").getValue().determinant(), 1e-6, "Matrix determinant mismatch");
        });

        section("Reloaded: All List Combinations (26 types)", () -> {
            assertEquals(0, cfg2.getListVal("lists.empty_str").size(), "Empty list mismatch");
            assertEquals(2, cfg2.getLogicalListVal("lists.bool_list").size(), "Logical list mismatch");
            assertEquals(3, cfg2.getNumberListVal("lists.int_list").size(), "Int list mismatch");
            assertEquals(2, cfg2.getNumberListVal("lists.dec_list").size(), "Dec list mismatch");
            assertEquals(2, cfg2.getNumberListVal("lists.pct_list").size(), "Pct list mismatch");
            assertEquals(2, cfg2.getNumberListVal("lists.rq_list").size(), "RQ list mismatch");
            assertEquals(2, cfg2.getNumberListVal("lists.rng_list").size(), "Range list mismatch");
            assertEquals(2, cfg2.getNumberListVal("lists.time_list").size(), "Time list mismatch");
            assertEquals(2, cfg2.getVectorListVal("lists.vec3_list").size(), "Vec3 list mismatch");
            assertEquals(2, cfg2.getVectorListVal("lists.pos_list").size(), "BlockPos list mismatch");
            assertEquals(4, cfg2.getOtherListVal("lists.str_long_cond").size(), "Conditional long string list mismatch");
            var condStrList = cfg2.<StringType>getListVal("lists.str_long_cond");
            assertTrue(condStrList.containsOriginalValue(StringType.create("normal_entry")), "Positive item must match");
            assertFalse(condStrList.containsOriginalValue(StringType.create("anti_entry")), "Anti item must NOT match filter");
            assertTrue(condStrList.containsValue(
                    ru.mousecray.mousecore.api.customtype.values.logic.ConditionalValType.create(
                            StringType.create("anti_entry"),
                            ru.mousecray.mousecore.api.customtype.values.logic.PlusMinusType.TRUE
                    )), "Conditional anti entry must be physically present in list");
            assertEquals(2, cfg2.getOtherListVal("lists.enum_list").size(), "Enum list mismatch");
            assertEquals(2, cfg2.getOtherListVal("lists.color_list").size(), "Color list mismatch");
            assertEquals(2, cfg2.getOtherListVal("lists.regex_list").size(), "Regex list mismatch");
            assertEquals(2, cfg2.getOtherListVal("lists.expr_list").size(), "Expr list mismatch");
            assertEquals(2, cfg2.getOtherListVal("lists.block_list").size(), "Block list mismatch");
            assertEquals(2, cfg2.getOtherListVal("lists.item_list").size(), "Item list mismatch");
            assertEquals(2, cfg2.getOtherListVal("lists.stack_list").size(), "ItemStack list mismatch");
            assertEquals(2, cfg2.getOtherListVal("lists.entity_list").size(), "Entity list mismatch");
            assertEquals(2, cfg2.getOtherListVal("lists.dim_list").size(), "Dimension list mismatch");
            assertEquals(2, cfg2.getOtherListVal("lists.biome_list").size(), "Biome list mismatch");
            assertEquals(2, cfg2.getOtherListVal("lists.effect_list").size(), "Effect list mismatch");
            assertEquals(2, cfg2.getOtherListVal("lists.enchant_list").size(), "Enchantment list mismatch");
            assertEquals(2, cfg2.getOtherListVal("lists.particle_list").size(), "Particle list mismatch");
            assertEquals(2, cfg2.getOtherListVal("lists.sound_list").size(), "Sound list mismatch");
            assertEquals(2, cfg2.getOtherListVal("lists.tag_list").size(), "Tag list mismatch");
        });

        section("Runtime value adaptation & clamping checks", () -> {
            MouseConfigImpl cfg = buildFullTypesConfig();
            cfg.getIntegerVal("primitives.int_disjoint").setInt(20);
            assertEquals(10, cfg.getIntegerVal("primitives.int_disjoint").getInt(), "Disjoint range clamping to 10 failed");
            cfg.getIntegerVal("primitives.int_disjoint").setInt(40);
            assertEquals(50, cfg.getIntegerVal("primitives.int_disjoint").getInt(), "Disjoint range clamping to 50 failed");

            cfg.getVector3dVal("primitives.vec3_val").setDouble(-99.0, 99.0, 5.0);
            assertClose(0.0, cfg.getVector3dVal("primitives.vec3_val").getDoubleX(), 1e-6, "Vec3 X clamp failed");
            assertClose(10.0, cfg.getVector3dVal("primitives.vec3_val").getDoubleY(), 1e-6, "Vec3 Y clamp failed");

            var     intList  = cfg.<IntegralType>getNumberListVal("lists.int_list");
            boolean intAdded = intList.addOriginalValue(IntegralType.create(9999));
            assertTrue(intAdded, "addOriginalValue for intList returned false! list=" + intList.getList());
            assertTrue(intList.containsOriginalValue(IntegralType.create(100)),
                    "List number clamping on add failed, actual list=" + intList.getList());

            var     vecList  = cfg.<DecimalType, Vector3dType>getVectorListVal("lists.vec3_list");
            boolean vecAdded = vecList.addOriginalValue(Vector3dType.create(50.0, -50.0, 5.0));
            assertTrue(vecAdded, "addOriginalValue for vecList returned false! list=" + vecList.getList());
            assertTrue(vecList.containsOriginalValue(Vector3dType.create(10.0, 0.0, 5.0)),
                    "List vector clamping on add failed, actual list=" + vecList.getList());
        });

        section("Tag parsing fallback with and without '#'", () -> {
            String text = Files.readString(mocFile.toPath(), StandardCharsets.UTF_8)
                    .replace("● Tag → #minecraft:logs", "● Tag → minecraft:planks");
            Files.writeString(mocFile.toPath(), text, StandardCharsets.UTF_8);

            MouseConfigImpl cfg = buildFullTypesConfig();
            assertEquals(ConfigIOResultType.SUCCESS, cfg.loadInternal().getType(), "Load tag without '#' failed");
            assertEquals("planks", cfg.getTagVal("mc.tag").getPath(), "Tag fallback without '#' failed");
        });
    }

    private static void verifyBuilderValidation() {
        // 1. Default outside range
        MouseConfigBuilderImpl badInt = MouseConfigBuilderImpl.create("t", "bad1", TEST_DIR);
        badInt.createDictionary(ConfigLang.EN_US).setFixedLanguage(ConfigLang.EN_US).setDefaults().buildDictionary();
        badInt.createSection(null, "s", "S").buildSection();
        assertThrows(IllegalStateException.class, () ->
                        badInt.createParameter("s", "p", "P").createInteger()
                                .setDefaultValue(IntegralType.create(999))
                                .addValidRange(IntegralType.create(1), IntegralType.create(10))
                                .buildInteger().buildParameter(),
                "Default outside range must throw IllegalStateException");

        // 2. RangeType default outside boundary / span
        MouseConfigBuilderImpl badRng = MouseConfigBuilderImpl.create("t", "bad2", TEST_DIR);
        badRng.createDictionary(ConfigLang.EN_US).setFixedLanguage(ConfigLang.EN_US).setDefaults().buildDictionary();
        badRng.createSection(null, "s", "S").buildSection();
        assertThrows(IllegalStateException.class, () ->
                        badRng.createParameter("s", "r", "R").createRange()
                                .setDefaultValue(RangeType.create(0.0, 5.0))
                                .setDisabledValue(RangeType.create(10.0, 12.0))
                                .addValidBoundary(10.0, 50.0)
                                .buildRange().buildParameter(),
                "Range default outside boundary must throw");

        // 3. List default entry outside range
        MouseConfigBuilderImpl badList = MouseConfigBuilderImpl.create("t", "bad3", TEST_DIR);
        badList.createDictionary(ConfigLang.EN_US).setFixedLanguage(ConfigLang.EN_US).setDefaults().buildDictionary();
        badList.createSection(null, "s", "S").buildSection();
        assertThrows(IncorrectOperationException.class, () ->
                        badList.createParameter("s", "l", "L").createList().setIntegralType()
                                .addValidRange(IntegralType.create(1), IntegralType.create(10))
                                .createDefaultValues().putValue(IntegralType.create(99)).buildContainer()
                                .buildNumberList().buildParameter(),
                "List default element outside range must throw");
    }

    private static MouseConfigImpl buildFullTypesConfig() {
        MouseConfigBuilderImpl b = MouseConfigBuilderImpl.create("testmod", NAME, TEST_DIR);
        b.createDictionary(ConfigLang.EN_US)
                .setFallbackLanguage(ConfigLang.EN_US)
                .setFixedLanguage(ConfigLang.EN_US)
                .setDefaults()
                .buildDictionary();

        b.createSection(null, "primitives", "Primitives").buildSection();
        b.createSection(null, "other", "Other Types").buildSection();
        b.createSection(null, "mc", "Minecraft Types").buildSection();
        b.createSection(null, "containers", "Containers").buildSection();
        b.createSection(null, "lists", "All Lists").buildSection();

        // --- Primitives ---
        b.createParameter("primitives", "flag", "Flag")
                .createPlusMinus().setDefaultValue(PlusMinusType.TRUE).buildPlusMinus().buildParameter();

        b.createParameter("primitives", "int_val", "Int Val")
                .createInteger()
                .setDefaultValue(IntegralType.create(42))
                .addValidRange(IntegralType.create(0), IntegralType.create(100))
                .enableThresholdConfiguration().enableStandardConfiguration()
                .buildInteger().buildParameter();

        b.createParameter("primitives", "int_disjoint", "Disjoint Int")
                .createInteger()
                .setDefaultValue(IntegralType.create(5))
                .setDisabledValue(IntegralType.create(1))
                .addValidRange(IntegralType.create(1), IntegralType.create(10))
                .addValidRange(IntegralType.create(50), IntegralType.create(100))
                .buildInteger().buildParameter();

        b.createParameter("primitives", "dec_val", "Dec Val")
                .createDecimal()
                .setDefaultValue(DecimalType.create(3.14))
                .addValidRange(DecimalType.create(-10.0), DecimalType.create(10.0))
                .buildDecimal().buildParameter();

        b.createParameter("primitives", "pct_val", "Pct Val")
                .createPercent()
                .setDefaultValue(PercentType.create(75.5))
                .addValidRange(PercentType.create(0.0), PercentType.create(100.0))
                .buildPercent().buildParameter();

        b.createParameter("primitives", "rq_val", "Random Qty")
                .createRandomQuantity()
                .setDefaultValue(RandomQuantityType.create(PercentType.create(80.0), IntegralType.create(2), IntegralType.create(5)))
                .setDisabledValue(RandomQuantityType.MIN)
                .buildRandomQuantity().buildParameter();

        b.createParameter("primitives", "rng_val", "Range Val")
                .createRange()
                .setDefaultValue(RangeType.create(12.0, 25.0))
                .setDisabledValue(RangeType.create(10.0, 12.0))
                .addValidBoundary(10.0, 50.0)
                .addValidSpan(2.0, 30.0)
                .enableThresholdConfiguration()
                .buildRange().buildParameter();

        b.createParameter("primitives", "time_val", "Time Val")
                .createTime()
                .setDefaultValue(TimeType.create(2, TimeType.Unit.MINUTES))
                .setDisabledValue(TimeType.create(1, TimeType.Unit.SECONDS))
                .addValidRange(TimeType.create(1, TimeType.Unit.SECONDS), TimeType.create(1, TimeType.Unit.HOURS))
                .buildTime().buildParameter();

        b.createParameter("primitives", "vec3_val", "Vec3 Val")
                .createVector3d()
                .setDefaultValue(Vector3dType.create(1.5, 5.0, 8.5))
                .setDisabledValue(Vector3dType.ZERO)
                .addValidRangeX(DecimalType.create(0.0), DecimalType.create(10.0))
                .addValidRangeY(DecimalType.create(0.0), DecimalType.create(10.0))
                .addValidRangeZ(DecimalType.create(0.0), DecimalType.create(10.0))
                .buildVector3d().buildParameter();

        b.createParameter("primitives", "pos_val", "BlockPos Val")
                .createBlockPos()
                .setDefaultValue(BlockPosType.create(10, 64, -5))
                .setDisabledValue(BlockPosType.ZERO)
                .addValidRangeX(IntegralType.create(-100), IntegralType.create(100))
                .addValidRangeY(IntegralType.create(0), IntegralType.create(255))
                .addValidRangeZ(IntegralType.create(-100), IntegralType.create(100))
                .buildBlockPos().buildParameter();

        // --- Other ---
        b.createParameter("other", "str_multi", "Multiline Str")
                .createString()
                .setStringFormatHint("plain text")
                .setDefaultValue(StringType.create("Hello\n\n#HashLine\nWorld"))
                .buildString().buildParameter();

        b.createParameter("other", "str_empty", "Empty Str")
                .createString().setDefaultValue(StringType.create("")).buildString().buildParameter();

        b.createParameter("other", "enum_val", "Enum Val")
                .createEnum(Mode.class).setDefaultValue(EnumType.create(Mode.BETA)).buildEnum().buildParameter();

        b.createParameter("other", "color_val", "Color Val")
                .createColor().setDefaultValue(ColorType.create(0xFF336699)).buildColor().buildParameter();

        b.createParameter("other", "regex_val", "Regex Val")
                .createRegex().setDefaultValue(RegexType.create("^item_\\d+$")).buildRegex().buildParameter();

        b.createParameter("other", "expr_val", "Expr Val")
                .createExpression()
                .addAllowedVariable("x").addAllowedVariable("y")
                .setDefaultValue(ExpressionType.create("{x} * 2 + {y}"))
                .buildExpression().buildParameter();

        var customPar = b.createParameter("other", "custom_builder_val", "Custom Value");
        customPar.createValue((IConfigValueBuilder<ConfigValDecimal, ConfigParameterBuilder>) () -> {
            customPar.setValue(new ConfigValDecimalImpl(
                    DecimalType.create(7.7), DecimalType.NULL, null,
                    false, false, false, false, null, null, null, null
            ));
            return customPar;
        }).buildValue().buildParameter();

        // --- Minecraft ---
        CompoundTag itemTag = new CompoundTag();
        itemTag.putInt("CustomModelData", 7);

        b.createParameter("mc", "block", "Block")
                .createBlock().setDefaultValue(MinecraftBlockType.create("minecraft", "stone")).buildBlock().buildParameter();
        b.createParameter("mc", "item", "Item")
                .createItem().setDefaultValue(MinecraftItemType.create("minecraft", "diamond")).buildItem().buildParameter();
        b.createParameter("mc", "item_stack", "ItemStack")
                .createItemStack().setDefaultValue(MinecraftItemStackType.create(
                        MinecraftItemType.create("minecraft", "diamond_sword"),
                        RandomQuantityType.create(PercentType.MAX, IntegralType.create(1), IntegralType.create(2)),
                        NBTType.create(itemTag)
                )).buildItemStack().buildParameter();
        b.createParameter("mc", "tag", "Tag")
                .createTag(ValType.MINECRAFT_BLOCK).setDefaultValue(MinecraftTagType.create("minecraft", "logs", ValType.MINECRAFT_BLOCK)).buildTag().buildParameter();
        b.createParameter("mc", "entity", "Entity")
                .createEntity().setDefaultValue(MinecraftEntityType.create("minecraft", "zombie")).buildEntity().buildParameter();
        b.createParameter("mc", "dimension", "Dimension")
                .createDimension().setDefaultValue(MinecraftDimensionType.create("minecraft", "the_nether")).buildDimension().buildParameter();
        b.createParameter("mc", "biome", "Biome")
                .createBiome().setDefaultValue(MinecraftBiomeType.create("minecraft", "plains")).buildBiome().buildParameter();
        b.createParameter("mc", "effect", "Effect")
                .createEffect().setDefaultValue(MinecraftEffectType.create("minecraft", "strength")).buildEffect().buildParameter();
        b.createParameter("mc", "enchant", "Enchant")
                .createEnchantment().setDefaultValue(MinecraftEnchantmentType.create("minecraft", "sharpness")).buildEnchantment().buildParameter();
        b.createParameter("mc", "particle", "Particle")
                .createParticle().setDefaultValue(MinecraftParticleType.create("minecraft", "flame")).buildParticle().buildParameter();
        b.createParameter("mc", "sound", "Sound")
                .createSound().setDefaultValue(MinecraftSoundType.create("minecraft", "entity.player.levelup")).buildSound().buildParameter();

        // --- Containers ---
        CompoundTag subTag = new CompoundTag();
        subTag.putString("tag", "nested");
        CompoundTag rootTag = new CompoundTag();
        rootTag.putInt("power", 42);
        rootTag.put("sub", subTag);

        b.createParameter("containers", "nbt_val", "NBT Val")
                .createNBT().setDefaultValue(NBTType.create(rootTag)).buildNBT().buildParameter();
        b.createParameter("containers", "nbt_empty", "NBT Empty")
                .createNBT().setDefaultValue(NBTType.EMPTY).buildNBT().buildParameter();

        List<IValType> tupleSchema = List.of(ValType.SIMPLE_STRING, ValType.INTEGRAL);
        b.createParameter("containers", "tuple_val", "Tuple Val")
                .createTuple(tupleSchema,
                        SimpleTupleType.create(tupleSchema, StringType.create("sword"), IntegralType.create(3)),
                        SimpleTupleType.create(tupleSchema, StringType.create("none"), IntegralType.create(0)))
                .buildTuple().buildParameter();

        Map<StringType, IntegralType> mapInline = new LinkedHashMap<>();
        mapInline.put(StringType.create("k1"), IntegralType.create(1));
        mapInline.put(StringType.create("k2"), IntegralType.create(2));

        Map<StringType, IntegralType> mapMulti = new LinkedHashMap<>();
        mapMulti.put(StringType.create("a"), IntegralType.create(10));
        mapMulti.put(StringType.create("b"), IntegralType.create(20));
        mapMulti.put(StringType.create("c"), IntegralType.create(30));
        mapMulti.put(StringType.create("d"), IntegralType.create(40));

        b.createParameter("containers", "map_empty", "Map Empty")
                .<StringType, IntegralType>createMap(ValType.SIMPLE_STRING, ValType.INTEGRAL).buildMap().buildParameter();
        b.createParameter("containers", "map_inline", "Map Inline")
                .<StringType, IntegralType>createMap(ValType.SIMPLE_STRING, ValType.INTEGRAL)
                .setDefaultValue(SimpleMapType.create(ValType.SIMPLE_STRING, ValType.INTEGRAL, mapInline))
                .buildMap().buildParameter();
        b.createParameter("containers", "map_multi", "Map Multi")
                .<StringType, IntegralType>createMap(ValType.SIMPLE_STRING, ValType.INTEGRAL)
                .setDefaultValue(SimpleMapType.create(ValType.SIMPLE_STRING, ValType.INTEGRAL, mapMulti))
                .buildMap().buildParameter();

        List<IValType> tblSchema = List.of(ValType.SIMPLE_STRING, ValType.DECIMAL);
        b.createParameter("containers", "table_empty", "Table Empty")
                .createTable(tblSchema).buildTable().buildParameter();
        b.createParameter("containers", "table_inline", "Table Inline")
                .createTable(tblSchema)
                .setDefaultValue(SimpleTableType.create(tblSchema,
                        SimpleTupleType.create(tblSchema, StringType.create("row1"), DecimalType.create(1.5))))
                .buildTable().buildParameter();
        b.createParameter("containers", "table_multi", "Table Multi")
                .createTable(tblSchema)
                .setDefaultValue(SimpleTableType.create(tblSchema,
                        SimpleTupleType.create(tblSchema, StringType.create("r1"), DecimalType.create(10.0)),
                        SimpleTupleType.create(tblSchema, StringType.create("r2"), DecimalType.create(20.5)),
                        SimpleTupleType.create(tblSchema, StringType.create("r3"), DecimalType.create(99.5))))
                .buildTable().buildParameter();

        List<IValType> matSchema = List.of(ValType.DECIMAL, ValType.DECIMAL);
        b.createParameter("containers", "matrix", "Matrix")
                .createMatrix(matSchema,
                        SimpleMatrixType.create(new double[][]{ { 1.0, 2.0 }, { 3.0, 4.0 } }),
                        SimpleMatrixType.createIdentity(2))
                .buildMatrix().buildParameter();

        // --- ALL Lists ---
        b.createParameter("lists", "empty_str", "Empty Str List")
                .createList().setStringType().buildOtherList().buildParameter();

        b.createParameter("lists", "bool_list", "Bool List")
                .createList().setPlusMinusType().createDefaultValues()
                .putValues(PlusMinusType.TRUE, PlusMinusType.FALSE).buildContainer()
                .buildLogicalList().buildParameter();

        b.createParameter("lists", "int_list", "Int List")
                .createList().setIntegralType()
                .addValidRange(IntegralType.create(0), IntegralType.create(100))
                .createDefaultValues().putValues(IntegralType.create(1), IntegralType.create(2), IntegralType.create(50)).buildContainer()
                .buildNumberList().buildParameter();

        b.createParameter("lists", "dec_list", "Dec List")
                .createList().setDecimalType()
                .addValidRange(DecimalType.create(0.0), DecimalType.create(10.0))
                .createDefaultValues().putValues(DecimalType.create(1.2), DecimalType.create(5.8)).buildContainer()
                .buildNumberList().buildParameter();

        b.createParameter("lists", "pct_list", "Pct List")
                .createList().setPercentType().createDefaultValues()
                .putValues(PercentType.create(10.0), PercentType.create(90.0)).buildContainer()
                .buildNumberList().buildParameter();

        b.createParameter("lists", "rq_list", "RQ List")
                .createList().setRandomQuantityType().createDefaultValues()
                .putValues(RandomQuantityType.create(PercentType.create(50), IntegralType.create(1), IntegralType.create(2)),
                        RandomQuantityType.create(PercentType.create(100), IntegralType.create(3), IntegralType.create(5)))
                .buildContainer()
                .buildNumberList().buildParameter();

        b.createParameter("lists", "rng_list", "Range List")
                .createList().setRangeType().createDefaultValues()
                .putValues(RangeType.create(1, 5), RangeType.create(10, 20)).buildContainer()
                .buildNumberList().buildParameter();

        b.createParameter("lists", "time_list", "Time List")
                .createList().setTimeType().createDefaultValues()
                .putValues(TimeType.create(10, TimeType.Unit.SECONDS), TimeType.create(1, TimeType.Unit.MINUTES)).buildContainer()
                .buildNumberList().buildParameter();

        b.createParameter("lists", "vec3_list", "Vec3 List")
                .createList().setVector3dType()
                .addValidRangeX(DecimalType.create(0.0), DecimalType.create(10.0))
                .addValidRangeY(DecimalType.create(0.0), DecimalType.create(10.0))
                .addValidRangeZ(DecimalType.create(0.0), DecimalType.create(10.0))
                .createDefaultValues()
                .putValues(Vector3dType.create(1, 2, 3), Vector3dType.create(4, 5, 6)).buildContainer()
                .buildVector3List().buildParameter();

        b.createParameter("lists", "pos_list", "BlockPos List")
                .createList().setBlockPosType().createDefaultValues()
                .putValues(BlockPosType.create(1, 2, 3), BlockPosType.create(-1, 64, 10)).buildContainer()
                .buildVector3List().buildParameter();

        b.createParameter("lists", "str_long_cond", "Cond Str List")
                .createList().setStringType()
                .setConditional().setUnique()
                .createDefaultValues()
                .putValue(StringType.create("very_long_entry_number_one_to_force_line_wrapping_in_moc_file_output_1234567890"))
                .putValue(StringType.create("very_long_entry_number_two_to_force_line_wrapping_in_moc_file_output_1234567890"))
                .putValue(StringType.create("normal_entry"))
                .putValue(StringType.create("anti_entry"), true)
                .buildContainer()
                .createDisabledValues()
                .putValue(StringType.create("disabled_item"))
                .buildContainer()
                .buildOtherList().buildParameter();

        b.createParameter("lists", "enum_list", "Enum List")
                .createList().setEnumType(Mode.class).createDefaultValues()
                .putValues(EnumType.create(Mode.ALPHA), EnumType.create(Mode.GAMMA)).buildContainer()
                .buildOtherList().buildParameter();

        b.createParameter("lists", "color_list", "Color List")
                .createList().setColorType().createDefaultValues()
                .putValues(ColorType.WHITE, ColorType.create(0xFF00AAFF)).buildContainer()
                .buildOtherList().buildParameter();

        b.createParameter("lists", "regex_list", "Regex List")
                .createList().setRegexType().createDefaultValues()
                .putValues(RegexType.create("a+"), RegexType.create("b*")).buildContainer()
                .buildOtherList().buildParameter();

        b.createParameter("lists", "expr_list", "Expr List")
                .createList().setExpressionType().createDefaultValues()
                .putValues(ExpressionType.create("1+2"), ExpressionType.create("3*4")).buildContainer()
                .buildOtherList().buildParameter();

        b.createParameter("lists", "block_list", "Block List")
                .createList().setBlockType().createDefaultValues()
                .putValues(MinecraftBlockType.create("minecraft", "stone"), MinecraftBlockType.create("minecraft", "dirt")).buildContainer()
                .buildOtherList().buildParameter();

        b.createParameter("lists", "item_list", "Item List")
                .createList().setItemType().createDefaultValues()
                .putValues(MinecraftItemType.create("minecraft", "apple"), MinecraftItemType.create("minecraft", "bread")).buildContainer()
                .buildOtherList().buildParameter();

        b.createParameter("lists", "stack_list", "Stack List")
                .createList().setItemStackType().createDefaultValues()
                .putValues(MinecraftItemStackType.create(MinecraftItemType.create("minecraft", "stick"), 4),
                        MinecraftItemStackType.create(MinecraftItemType.create("minecraft", "coal"), 8)).buildContainer()
                .buildOtherList().buildParameter();

        b.createParameter("lists", "entity_list", "Entity List")
                .createList().setEntityType().createDefaultValues()
                .putValues(MinecraftEntityType.create("minecraft", "cow"), MinecraftEntityType.create("minecraft", "pig")).buildContainer()
                .buildOtherList().buildParameter();

        b.createParameter("lists", "dim_list", "Dim List")
                .createList().setDimensionType().createDefaultValues()
                .putValues(MinecraftDimensionType.OVERWORLD, MinecraftDimensionType.create("minecraft", "the_end")).buildContainer()
                .buildOtherList().buildParameter();

        b.createParameter("lists", "biome_list", "Biome List")
                .createList().setBiomeType().createDefaultValues()
                .putValues(MinecraftBiomeType.create("minecraft", "forest"), MinecraftBiomeType.create("minecraft", "desert")).buildContainer()
                .buildOtherList().buildParameter();

        b.createParameter("lists", "effect_list", "Effect List")
                .createList().setEffectType().createDefaultValues()
                .putValues(MinecraftEffectType.SPEED, MinecraftEffectType.create("minecraft", "haste")).buildContainer()
                .buildOtherList().buildParameter();

        b.createParameter("lists", "enchant_list", "Enchant List")
                .createList().setEnchantmentType().createDefaultValues()
                .putValues(MinecraftEnchantmentType.UNBREAKING, MinecraftEnchantmentType.create("minecraft", "mending")).buildContainer()
                .buildOtherList().buildParameter();

        b.createParameter("lists", "particle_list", "Particle List")
                .createList().setParticleType().createDefaultValues()
                .putValues(MinecraftParticleType.POOF, MinecraftParticleType.create("minecraft", "smoke")).buildContainer()
                .buildOtherList().buildParameter();

        b.createParameter("lists", "sound_list", "Sound List")
                .createList().setSoundType().createDefaultValues()
                .putValues(MinecraftSoundType.create("minecraft", "entity.experience_orb.pickup"),
                        MinecraftSoundType.create("minecraft", "block.anvil.land")).buildContainer()
                .buildOtherList().buildParameter();

        b.createParameter("lists", "tag_list", "Tag List")
                .createList().setTagType(ValType.MINECRAFT_ITEM).createDefaultValues()
                .putValues(MinecraftTagType.create("minecraft", "planks", ValType.MINECRAFT_ITEM),
                        MinecraftTagType.create("minecraft", "wool", ValType.MINECRAFT_ITEM)).buildContainer()
                .buildOtherList().buildParameter();

        return b.buildConfig();
    }
}