/*******************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 ******************************************************************************/

package ru.mousecray.mousecore.data;

import io.netty.buffer.Unpooled;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import ru.mousecray.mousecore.TestHarness;
import ru.mousecray.mousecore.api.customtype.CustomType;
import ru.mousecray.mousecore.api.customtype.OtherType;
import ru.mousecray.mousecore.api.customtype.type.IValType;
import ru.mousecray.mousecore.api.customtype.type.ValType;
import ru.mousecray.mousecore.api.customtype.values.collection.*;
import ru.mousecray.mousecore.api.customtype.values.logic.ConditionType;
import ru.mousecray.mousecore.api.customtype.values.logic.PlusMinusType;
import ru.mousecray.mousecore.api.customtype.values.minecraft.*;
import ru.mousecray.mousecore.api.customtype.values.number.*;
import ru.mousecray.mousecore.api.customtype.values.other.*;
import ru.mousecray.mousecore.api.customtype.values.vec3.BlockPosType;
import ru.mousecray.mousecore.api.customtype.values.vec3.Vector3dType;
import ru.mousecray.mousecore.api.data.MouseData;
import ru.mousecray.mousecore.api.data.MouseDataSect;
import ru.mousecray.mousecore.api.data.MouseDataVal;
import ru.mousecray.mousecore.api.data.io.MouseDataOptions;
import ru.mousecray.mousecore.api.error.UnsupportedValException;

import java.io.File;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class MouseDataTest {

    public enum TestMode {ALPHA, BETA, GAMMA}

    /**
     * Сторонний кастомный тип без бинарного кодека для проверки авто-фоллбэка
     */
    public static final class CustomFallbackType extends OtherType<String> {
        static {
            storage.put(CustomFallbackType.class, CustomFallbackType::new);
        }

        public CustomFallbackType(String value)                    { super(value); }
        @Override public IValType getValType()                     { return ValType.UNDEFINED; }
        @Override public CustomFallbackType createType(Object val) { return new CustomFallbackType(String.valueOf(val)); }
    }

    public static void run() {
        TestHarness.beginSuite("MouseData Binary Storage Suite");

        TestHarness.section("1. Hierarchy and Path Navigation", () -> {
            MouseData     data = MouseData.create();
            MouseDataSect root = data.getRoot();

            root.putValByPath("server.settings.motd", StringType.create("Welcome to Mousecore!"));
            root.putValByPath("server.settings.max_players", IntegralType.create(100L));
            root.putValByPath("world.spawn.pos", BlockPosType.create(10, 64, -25));

            TestHarness.assertEquals("Welcome to Mousecore!", root.getValByPath("server.settings.motd", StringType.class).asString(), "MOTD path check");
            TestHarness.assertEquals(100L, root.getValByPath("server.settings.max_players", IntegralType.class).asLong(), "Max players path check");

            BlockPosType pos = root.getValByPath("world.spawn.pos", BlockPosType.class);
            TestHarness.assertNotNull(pos, "Spawn pos exists");
            TestHarness.assertEquals(10L, pos.asLongX(), "X coord");
            TestHarness.assertEquals(64L, pos.asLongY(), "Y coord");
            TestHarness.assertEquals(-25L, pos.asLongZ(), "Z coord");
        });

        TestHarness.section("2. All Builtin Types Roundtrip (RAW, StringPool, GZIP)", () -> {
            MouseData data = MouseData.create();
            fillTestData(data.getRoot());

            MouseDataOptions[] optionVariants = new MouseDataOptions[]{
                    MouseDataOptions.RAW,
                    MouseDataOptions.DEFAULT,    // StringPool only
                    new MouseDataOptions(true, false), // GZIP only
                    MouseDataOptions.COMPRESSED  // GZIP + StringPool
            };

            for (MouseDataOptions opt : optionVariants) {
                byte[] bytes = data.toByteArray(opt);
                TestHarness.assertTrue(bytes.length > 0, "Bytes generated for " + opt);

                MouseData loaded = MouseData.readFrom(bytes);
                assertTestDataEquals(data.getRoot(), loaded.getRoot(), opt.toString());
            }
        });

        TestHarness.section("3. Atomic File IO Roundtrip", () -> {
            File tempFile = new File("build/tmp/test_mousedata.mdat");
            if (tempFile.exists()) tempFile.delete();

            MouseData original = MouseData.create();
            fillTestData(original.getRoot());

            original.writeTo(tempFile, MouseDataOptions.COMPRESSED);
            TestHarness.assertTrue(tempFile.exists(), "File written to disk");

            MouseData loaded = MouseData.readFrom(tempFile);
            assertTestDataEquals(original.getRoot(), loaded.getRoot(), "File IO");
            tempFile.delete();
        });

        TestHarness.section("4. FriendlyByteBuf Network IO Roundtrip", () -> {
            MouseData original = MouseData.create();
            fillTestData(original.getRoot());

            FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
            original.writeTo(buf, MouseDataOptions.DEFAULT);

            MouseData loaded = MouseData.readFrom(buf);
            assertTestDataEquals(original.getRoot(), loaded.getRoot(), "FriendlyByteBuf");
            buf.release();
        });

        TestHarness.section("5. Custom Type Auto String-Fallback", () -> {
            MouseData data = MouseData.create();
            data.getRoot().put("custom_val", new CustomFallbackType("dynamic_payload_12345"));

            byte[]    bytes  = data.toByteArray(MouseDataOptions.DEFAULT);
            MouseData loaded = MouseData.readFrom(bytes);

            CustomType<?> val = loaded.getRoot().getVal("custom_val");
            TestHarness.assertNotNull(val, "Custom type loaded");
            TestHarness.assertEquals("dynamic_payload_12345", val.toString(), "Custom type string payload preserved");
        });

        TestHarness.section("6. ConditionType Rejection", () -> {
            MouseData data = MouseData.create();
            data.getRoot().put("invalid_cond", ConditionType.ANY("Any"));

            TestHarness.assertThrows(UnsupportedValException.class, () -> {
                data.toByteArray(MouseDataOptions.RAW);
            }, "ConditionType must throw UnsupportedValException on binary write");
        });

        TestHarness.section("7. Thread Safety Mode", () -> {
            MouseData safeData     = MouseData.createThreadSafe();
            int       threads      = 8;
            int       opsPerThread = 200;

            ExecutorService pool  = Executors.newFixedThreadPool(threads);
            CountDownLatch  latch = new CountDownLatch(threads);

            for (int t = 0; t < threads; t++) {
                int threadId = t;
                pool.submit(() -> {
                    for (int i = 0; i < opsPerThread; i++) {
                        safeData.getRoot().putValByPath("thread_" + threadId + ".key_" + i, IntegralType.create(i));
                    }
                    latch.countDown();
                });
            }

            TestHarness.assertTrue(latch.await(5, TimeUnit.SECONDS), "Concurrent writes completed in time");
            pool.shutdown();

            for (int t = 0; t < threads; t++) {
                TestHarness.assertTrue(safeData.getRoot().hasSect("thread_" + t), "Subsect exists for thread " + t);
                TestHarness.assertEquals(opsPerThread, safeData.getRoot().getSect("thread_" + t).getValueCount(), "Keys count for thread " + t);
            }
        });
    }

    private static void fillTestData(MouseDataSect root) {
        // 1. Скаляры и числа
        root.put("pm", PlusMinusType.TRUE);
        root.put("int", IntegralType.create(1234567890123L));
        root.put("dec", DecimalType.create(3.1415926535D));
        root.put("pct", PercentType.create(75.5D));
        root.put("time", TimeType.create(1200L));
        root.put("range", RangeType.create(10.0D, 50.0D, true, false));
        root.put("rand_qty", RandomQuantityType.create(PercentType.create(80.0D), IntegralType.create(1L), IntegralType.create(5L)));

        // 2. Векторы
        root.put("vec", Vector3dType.create(1.5D, -2.5D, 3.75D));
        root.put("bpos", BlockPosType.create(-100, 72, 250));

        // 3. Строки, цвета, регулярки, выражения, enum
        root.put("str", StringType.create("Hello Binary World"));
        root.put("col", ColorType.create(255, 128, 0, 200));
        root.put("regex", RegexType.create("[a-z]+", 2));
        root.put("expr", ExpressionType.create("2 * pi * {r}"));
        root.put("enum", EnumType.create(TestMode.BETA));

        // 4. Minecraft типы
        root.put("mc_block", MinecraftBlockType.create("minecraft", "diamond_block"));
        root.put("mc_item", MinecraftItemType.create("minecraft", "netherite_sword"));
        root.put("mc_biome", MinecraftBiomeType.PLAINS);
        root.put("mc_dim", MinecraftDimensionType.OVERWORLD);
        root.put("mc_effect", MinecraftEffectType.SPEED);
        root.put("mc_ench", MinecraftEnchantmentType.SHARPNESS);
        root.put("mc_entity", MinecraftEntityType.CREEPER);
        root.put("mc_particle", MinecraftParticleType.FLAME);
        root.put("mc_sound", MinecraftSoundType.create("minecraft", "entity.experience_orb.pickup"));
        root.put("mc_tag", MinecraftTagType.create("minecraft", "dirt", ValType.MINECRAFT_BLOCK));

        // ItemStack с NBT
        CompoundTag stackTag = new CompoundTag();
        stackTag.putString("CustomName", "Excalibur");
        root.put("mc_stack", MinecraftItemStackType.create(
                MinecraftItemType.create("minecraft", "diamond_sword"),
                RandomQuantityType.create(PercentType.MAX, IntegralType.create(1L), IntegralType.create(1L)),
                NBTType.create(stackTag)
        ));

        // 5. Контейнеры
        CompoundTag nbtTag = new CompoundTag();
        nbtTag.putInt("Score", 42);
        root.put("nbt", NBTType.create(nbtTag));

        root.put("list", SimpleListType.create(ValType.INTEGRAL, false, true, List.of(
                IntegralType.create(1L), IntegralType.create(2L), IntegralType.create(3L)
        )));

        root.put("tuple", SimpleTupleType.create(
                List.of(ValType.SIMPLE_STRING, ValType.DECIMAL),
                StringType.create("Level"), DecimalType.create(99.9D)
        ));

        root.put("table", SimpleTableType.create(
                List.of(ValType.SIMPLE_STRING, ValType.INTEGRAL),
                SimpleTupleType.create(List.of(ValType.SIMPLE_STRING, ValType.INTEGRAL), StringType.create("A"), IntegralType.create(1L)),
                SimpleTupleType.create(List.of(ValType.SIMPLE_STRING, ValType.INTEGRAL), StringType.create("B"), IntegralType.create(2L))
        ));

        root.put("matrix", SimpleMatrixType.create(new double[][]{ { 1.0, 2.0 }, { 3.0, 4.0 } }));

        root.put("map", SimpleMapType.create(
                ValType.SIMPLE_STRING, ValType.DECIMAL,
                StringType.create("pi"), DecimalType.create(3.14D)
        ));
    }

    private static void assertTestDataEquals(MouseDataSect expected, MouseDataSect actual, String context) {
        TestHarness.assertEquals(expected.getValueCount(), actual.getValueCount(), context + " value count match");
        for (MouseDataVal expVal : expected.getValues()) {
            CustomType<?> actVal = actual.getVal(expVal.getName());
            TestHarness.assertNotNull(actVal, context + " value exists: " + expVal.getName());
            TestHarness.assertEquals(expVal.getValue(), actVal, context + " value equals: " + expVal.getName());
        }
    }
}