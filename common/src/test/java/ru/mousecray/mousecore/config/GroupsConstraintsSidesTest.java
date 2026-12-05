/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.config;

import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import org.apache.commons.lang3.tuple.Pair;
import ru.mousecray.mousecore.api.DisplayName;
import ru.mousecray.mousecore.api.config.io.ConfigIOResultType;
import ru.mousecray.mousecore.api.config.par.group.ConfigParGroup;
import ru.mousecray.mousecore.api.config.sect.ConfigSect;
import ru.mousecray.mousecore.api.config.utils.*;
import ru.mousecray.mousecore.api.customtype.range.Range;
import ru.mousecray.mousecore.api.customtype.range.RangeContainer;
import ru.mousecray.mousecore.api.customtype.type.ValType;
import ru.mousecray.mousecore.api.customtype.values.logic.PlusMinusType;
import ru.mousecray.mousecore.api.customtype.values.number.DecimalType;
import ru.mousecray.mousecore.api.customtype.values.number.IntegralType;
import ru.mousecray.mousecore.api.customtype.values.other.EnumType;
import ru.mousecray.mousecore.api.customtype.values.other.StringType;
import ru.mousecray.mousecore.core.config.MouseConfigImpl;
import ru.mousecray.mousecore.core.config.build.MouseConfigBuilderImpl;
import ru.mousecray.mousecore.core.config.par.group.ConfigParGroupImpl;
import ru.mousecray.mousecore.core.config.sync.ConfigSyncManager;
import ru.mousecray.mousecore.core.config.sync.ConfigSyncSnapshot;
import ru.mousecray.mousecore.core.config.utils.ConfigEnvironmentController;
import ru.mousecray.mousecore.core.config.val.ConfigValImpl;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.concurrent.atomic.AtomicInteger;

import static ru.mousecray.mousecore.config.TestHarness.*;

@SuppressWarnings({ "DataFlowIssue", "ResultOfMethodCallIgnored", "unchecked" })
public final class GroupsConstraintsSidesTest {

    public enum Tier {LOW, MID, HIGH}

    private static final String NAME = "groups_constraints_sides";

    public static void run() throws Exception {
        ensureBootstrap();
        File mocFile = new File(TEST_DIR, NAME + ".moc");
        if (mocFile.exists()) mocFile.delete();

        section("All 4 Parameter Groups + Custom Group + Disablers + CustomList", () -> {
            MouseConfigImpl cfg = buildComplexConfig(ConfigLang.EN_US);
            try {
                // Conditional group (по умолчанию ANY -> main=20.0, fallback=1.0)
                var cond = cfg.<DecimalType, StringType>getConditionalGroup("groups.cond_grp");
                assertClose(20.0, cond.getValue(StringType.create("anything")).asDouble(), 1e-6, "Conditional ANY mismatch");
                cond.setDisabled(true);
                assertClose(1.0, cond.getValue(StringType.create("anything")).asDouble(), 1e-6, "Conditional disabled must return fallback");
                cond.setDisabled(false);

                // Branch group (с numeric customList! Изначально ANY -> match=50.0, else=5.0)
                var branch = cfg.<DecimalType, IntegralType>getBranchGroup("groups.branch_grp");
                assertClose(50.0, branch.resolve(IntegralType.create(5)).asDouble(), 1e-6, "Branch ANY mismatch");
                branch.setDisabled(true);
                assertClose(5.0, branch.resolve(IntegralType.create(5)).asDouble(), 1e-6, "Branch disabled must return else");
                branch.setDisabled(false);

                // Phase group
                var phase = cfg.<DecimalType>getPhaseGroup("groups.phase_grp");
                assertClose(10.0, phase.select(5.0).asDouble(), 1e-6, "Phase 1 select mismatch");
                assertClose(30.0, phase.select(DecimalType.create(75.0)).asDouble(), 1e-6, "Phase 2 select mismatch");
                assertClose(0.0, phase.select(200.0).asDouble(), 1e-6, "Phase fallback mismatch");
                phase.setDisabled(true);
                assertClose(0.0, phase.select(5.0).asDouble(), 1e-6, "Phase disabled must return fallback");

                // Transformer group
                var trans = cfg.<StringType, StringType>getTransformerGroup("groups.trans_grp");
                assertEquals("REPLACED", trans.transform(StringType.create("orig"), StringType.create("ctx")).asString(), "Transformer ANY mismatch");
                trans.setDisabled(true);
                assertEquals("orig", trans.transform(StringType.create("orig"), StringType.create("ctx")).asString(), "Transformer disabled must return original");

                // Custom group
                var custom = cfg.<DecimalType, ConfigParGroup<DecimalType>>getGroup("groups.custom_grp");
                assertClose(9.5, custom.getMainValue().asDouble(), 1e-6, "Custom group main value mismatch");
            } finally {
                ConfigSyncManager.unregister(cfg);
            }
        });

        section("All Constraint types (DISABLED specific/relative/range + RELATION)", () -> {
            MouseConfigImpl cfg = buildComplexConfig(ConfigLang.EN_US);
            try {
                // 1) DISABLED IN_RANGE [10..20] on constr.driver_num (default=5 -> NOT disabled)
                assertFalse(cfg.getIntegerVal("constr.dis_in_range").isDisabled(), "dis_in_range should be enabled when driver=5");
                cfg.getIntegerVal("constr.driver_num").setInt(15);
                assertTrue(cfg.getIntegerVal("constr.dis_in_range").isDisabled(), "dis_in_range must disable when driver in [10..20]");
                assertTrue(cfg.getIntegerVal("constr.dis_in_range").isFrozen(), "Constrained-disabled param must be FROZEN");

                // 2) DISABLED specific LESS (driver < 3)
                cfg.getIntegerVal("constr.driver_num").setInt(2);
                assertTrue(cfg.getIntegerVal("constr.dis_less_3").isDisabled(), "dis_less_3 must disable when driver < 3");

                // 3) DISABLED relative MORE (target > driver): target=100, driver=2 -> 100 > 2 -> disabled!
                assertTrue(cfg.getIntegerVal("constr.dis_rel_more").isDisabled(), "dis_rel_more (100 > 2) must disable");
                cfg.getIntegerVal("constr.driver_num").setInt(200);
                assertFalse(cfg.getIntegerVal("constr.dis_rel_more").isDisabled(), "dis_rel_more (100 > 200) must be enabled");

                // 4) RELATION LESS (owner < driver_num), MORE_OR_EQUAL, NOT_EQUAL (with custom actionIfNotEqualConstraint), Logical NOT_EQUAL, String EQUAL
                cfg.getIntegerVal("constr.driver_num").setInt(10);
                cfg.getIntegerVal("constr.rel_less").setInt(50); // нарушает < 10 -> должен спуститься до 9
                assertEquals(9, cfg.getIntegerVal("constr.rel_less").getInt(), "RELATION LESS must clamp to driver-1 = 9");

                cfg.getIntegerVal("constr.rel_not_eq").setInt(10); // равен driver_num=10 -> actionIfNotEqualConstraint (+5 => 15)
                assertEquals(15, cfg.getIntegerVal("constr.rel_not_eq").getInt(), "RELATION NOT_EQUAL custom action (+5) failed");

                // Logical NOT_EQUAL (driver_bool=true -> rel_bool=true должен инвертироваться в false)
                cfg.getBooleanVal("constr.driver_bool").setTrue();
                cfg.getBooleanVal("constr.rel_bool_neq").setTrue();
                assertTrue(cfg.getBooleanVal("constr.rel_bool_neq").isFalse(), "Logical RELATION NOT_EQUAL must invert");

                // Enum RELATION EQUAL
                cfg.<Tier>getEnumVal("constr.driver_enum").setEnum(Tier.HIGH);
                assertEquals(Tier.HIGH, cfg.<Tier>getEnumVal("constr.rel_enum_eq").getEnum(), "Enum RELATION EQUAL failed");

                // Section disabler constraint: constr.disabler_target_sect is disabled -> sect_with_disabler_constr disables!
                ConfigSect driverSect = cfg.getSection(cfg.getSectionBase("constr_dis_driver").getName());
                driverSect.setDisabled(true);
                assertTrue(cfg.getIntegerVal("constr.dis_if_sect_disabled").isDisabled(), "Constraint on disabled section must trigger");
            } finally {
                ConfigSyncManager.unregister(cfg);
            }
        });

        section("3-level Deep Nesting + Parameter placement before/between/after + Disabler cascade", () -> {
            MouseConfigImpl cfg = buildComplexConfig(ConfigLang.EN_US);
            try {
                assertEquals(1, cfg.getIntegerVal("deep.before").getInt(), "Param before sub mismatch");
                assertEquals(2, cfg.getIntegerVal("deep.lvl1.lvl2.inner").getInt(), "3-level nested param mismatch");
                assertEquals(3, cfg.getIntegerVal("deep.between").getInt(), "Param between subs mismatch");
                assertEquals(4, cfg.getIntegerVal("deep.lvl1_b.leaf").getInt(), "Second branch leaf mismatch");
                assertEquals(5, cfg.getIntegerVal("deep.after").getInt(), "Param after subs mismatch");

                // Каскадное отключение через корневой ▢ дизейблер
                cfg.getSection(cfg.getSectionBase("deep").getName()).setDisabled(true);
                assertTrue(cfg.getIntegerVal("deep.lvl1.lvl2.inner").isDisabled(), "3-level child must disable when root disabled");
                assertTrue(cfg.getSectionBase("deep.lvl1.lvl2").isFrozen(), "Structurally disabled subsection must be FROZEN");
                assertEquals(-1, cfg.getIntegerVal("deep.lvl1.lvl2.inner").getInt(), "Disabled child must return disabledValue");

                // Сохранение и перезагрузка со всеми вложенностями
                assertEquals(ConfigIOResultType.SUCCESS, cfg.saveInternal(false).getType(), "Deep save failed");
                MouseConfigImpl reloaded = buildComplexConfig(ConfigLang.EN_US);
                assertEquals(ConfigIOResultType.SUCCESS, reloaded.loadInternal().getType(), "Deep reload failed");
                assertTrue(reloaded.getIntegerVal("deep.lvl1.lvl2.inner").isDisabled(), "Reloaded deep structural disable mismatch");
                assertEquals(-1, reloaded.getIntegerVal("deep.after").getInt(), "Disabled 'deep.after' must return -1");
                reloaded.getSection(reloaded.getSectionBase("deep").getName()).setDisabled(false);
                assertEquals(5, reloaded.getIntegerVal("deep.after").getInt(), "Reloaded 'deep.after' mismatch");
                ConfigSyncManager.unregister(reloaded);
            } finally {
                ConfigSyncManager.unregister(cfg);
            }
        });

        section("Sides, Environments (SINGLEPLAYER / MULTIPLAYER_CLIENT / DEDICATED_SERVER) & Network Sync", () -> {
            MouseConfigImpl cfg = buildComplexConfig(ConfigLang.EN_US);
            try {
                assertEquals(ConfigSide.CLIENT, cfg.getIntegerVal("sides.client_only").getSide(), "CLIENT side mismatch");
                assertEquals(ConfigSide.SERVER, cfg.getIntegerVal("sides.server_only").getSide(), "SERVER side mismatch");
                assertEquals(ConfigSide.SYNCED, cfg.getIntegerVal("sides.synced_val").getSide(), "SYNCED side mismatch");
                assertEquals(ConfigSide.COMMON, cfg.getIntegerVal("sides.common_inherited").getSide(), "COMMON side mismatch");

                // Проверка состояний (DEPRECATED, UNUSED, EXPERIMENTAL)
                assertTrue(cfg.getIntegerVal("sides.client_only").hasState(ConfigState.EXPERIMENTAL), "EXPERIMENTAL state missing");
                assertTrue(cfg.getSectionBase("sides").hasState(ConfigState.DEPRECATED), "DEPRECATED state on section missing");
                assertTrue(cfg.getIntegerVal("sides.server_only").hasState(ConfigState.UNUSED), "UNUSED state missing");

                // Проверка Environment -> isFrozen()
                ConfigEnvironmentController.setCurrent(ConfigEnvironment.MULTIPLAYER_CLIENT);
                assertFalse(cfg.getIntegerVal("sides.client_only").isFrozen(), "CLIENT must NOT be frozen on MULTIPLAYER_CLIENT");
                assertTrue(cfg.getIntegerVal("sides.server_only").isFrozen(), "SERVER must be frozen on MULTIPLAYER_CLIENT");
                assertTrue(cfg.getIntegerVal("sides.synced_val").isFrozen(), "SYNCED must be frozen on MULTIPLAYER_CLIENT");

                ConfigEnvironmentController.setCurrent(ConfigEnvironment.DEDICATED_SERVER);
                assertTrue(cfg.getIntegerVal("sides.client_only").isFrozen(), "CLIENT must be frozen on DEDICATED_SERVER");
                assertFalse(cfg.getIntegerVal("sides.server_only").isFrozen(), "SERVER must NOT be frozen on DEDICATED_SERVER");

                // Сетевая синхронизация через реальный FriendlyByteBuf
                ConfigEnvironmentController.setCurrent(ConfigEnvironment.DEDICATED_SERVER);
                cfg.getIntegerVal("sides.synced_val").setInt(777);
                ConfigSyncSnapshot serverSnap = cfg.collectNetworkSnapshot();
                assertTrue(serverSnap.getEntries().containsKey("sides.synced_val"), "Snapshot must contain SYNCED entry");
                assertFalse(serverSnap.getEntries().containsKey("sides.client_only"), "Snapshot must NOT contain CLIENT entry");
                assertFalse(serverSnap.getEntries().containsKey("sides.server_only"), "Snapshot must NOT contain SERVER entry");

                FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
                serverSnap.writeToBuf(buf);
                ConfigSyncSnapshot decodedSnap = ConfigSyncSnapshot.readFromBuf(buf);

                // Применяем на мультиплеер-клиенте
                MouseConfigImpl clientCfg = buildComplexConfig(ConfigLang.EN_US);
                clientCfg.getIntegerVal("sides.synced_val").setInt(111);
                ConfigEnvironmentController.setCurrent(ConfigEnvironment.MULTIPLAYER_CLIENT);
                ConfigSyncManager.applySnapshot(clientCfg, decodedSnap);

                assertEquals(777, clientCfg.getIntegerVal("sides.synced_val").getInt(), "Client must receive server SYNCED value 777");
                assertTrue(clientCfg.getIntegerVal("sides.synced_val").isSyncedFromServer(), "isSyncedFromServer must be true");
                assertTrue(clientCfg.getIntegerVal("sides.synced_val").isFrozen(), "Synced value must be frozen");

                // Отключение от сервера -> откат к локальным значениям клиента
                ConfigSyncManager.revertOverrides(clientCfg);
                assertEquals(111, clientCfg.getIntegerVal("sides.synced_val").getInt(), "Client must revert to local 111 on disconnect");
                assertFalse(clientCfg.getIntegerVal("sides.synced_val").isSyncedFromServer(), "isSyncedFromServer must be false after revert");
                ConfigSyncManager.unregister(clientCfg);
            } finally {
                ConfigEnvironmentController.setCurrent(ConfigEnvironment.SINGLEPLAYER);
                ConfigSyncManager.unregister(cfg);
            }
        });

        section("Cross-language Save (RU_RU) -> Load (EN_US) + Value & Global Listeners + ThreadSafety", () -> {
            MouseConfigImpl ruCfg = buildComplexConfig(ConfigLang.RU_RU);
            try {
                assertTrue(ruCfg.isThreadSafe(), "Config must be threadSafe");
                ruCfg.getIntegerVal("deep.before").setInt(88);
                assertEquals(ConfigIOResultType.SUCCESS, ruCfg.saveInternal(false).getType(), "RU save failed");

                String ruText = Files.readString(mocFile.toPath(), StandardCharsets.UTF_8);
                assertTrue(ruText.contains("🌏️ ru_ru"), "RU header lang missing");
                assertTrue(ruText.contains("Глубина"), "RU section displayName missing");

                // Загружаем русский файл в конфиг с активным EN_US -> DisplayName.matches обязан всё сматчить!
                MouseConfigImpl enCfg        = buildComplexConfig(ConfigLang.EN_US);
                AtomicInteger   valEvents    = new AtomicInteger();
                AtomicInteger   globalEvents = new AtomicInteger();

                enCfg.getIntegerVal("deep.before").addListener(ConfigThreadPolicy.IMMEDIATE, (val, oldV, newV) -> {
                    if (oldV.asInt() == 1 && newV.asInt() == 88) valEvents.incrementAndGet();
                });
                enCfg.addChangeListener(ConfigThreadPolicy.IMMEDIATE, (c, changes) -> globalEvents.addAndGet(changes.size()));

                assertEquals(ConfigIOResultType.SUCCESS, enCfg.loadInternal().getType(), "Loading RU file into EN config failed");
                assertEquals(88, enCfg.getIntegerVal("deep.before").getInt(), "Cross-language value mismatch");
                assertEquals(1, valEvents.get(), "ValueListener must fire once on cross-lang load");
                assertTrue(globalEvents.get() >= 1, "Global ChangeListener must fire on load");

                // Проверка reset() и уведомления слушателей
                enCfg.getIntegerVal("deep.before").reset();
                assertEquals(1, enCfg.getIntegerVal("deep.before").getInt(), "Reset must restore default 1");
                ConfigSyncManager.unregister(enCfg);
            } finally {
                ConfigSyncManager.unregister(ruCfg);
            }
        });
    }

    private static MouseConfigImpl buildComplexConfig(ConfigLang lang) {
        MouseConfigBuilderImpl b = MouseConfigBuilderImpl.create("testmod", NAME, TEST_DIR);
        b.setThreadSafe();
        b.createDictionary(ConfigLang.EN_US)
                .setFallbackLanguage(ConfigLang.EN_US)
                .setFixedLanguage(lang)
                .setDefaults()
                .buildDictionary();

        // --- Секция групп ---
        b.createSection(null, "groups", "Groups")
                .setDisplayName(ConfigLang.RU_RU, "Группы")
                .buildSection();

        b.createParameterGroup("groups", "cond_grp", "Cond Grp", ValType.DECIMAL, DecimalType.class)
                .createDisabler().setDefaultValue(PlusMinusType.FALSE).buildDisabler()
                .<StringType>createConditional(ValType.SIMPLE_STRING, StringType.class)
                .setMainValue(buildDecimalVal(b, 20.0, 1.0, 0.0, 100.0), DecimalType.create(1.0))
                .<StringType>configureTargetList()
                .createDefaultValues().putValue(StringType.create("vip")).buildContainer()
                .buildOtherList()
                .buildConditionGroup()
                .buildParameterGroup();

        b.createParameterGroup("groups", "branch_grp", "Branch Grp", ValType.DECIMAL, DecimalType.class)
                .createDisabler().setDefaultValue(PlusMinusType.FALSE).buildDisabler()
                .<IntegralType>createBranch(ValType.INTEGRAL, IntegralType.class)
                .setValues(buildDecimalVal(b, 50.0, 5.0, 0.0, 100.0), buildDecimalVal(b, 5.0, 5.0, 0.0, 100.0))
                .configureCustomList()
                .setIntegralType()
                .createDefaultValues().putValue(IntegralType.create(5)).buildContainer()
                .buildNumberList()
                .buildBranchGroup()
                .buildParameterGroup();

        b.createParameterGroup("groups", "phase_grp", "Phase Grp", ValType.DECIMAL, DecimalType.class)
                .createDisabler().setDefaultValue(PlusMinusType.FALSE).buildDisabler()
                .createPhase()
                .setFallback(buildDecimalVal(b, 0.0, 0.0, 0.0, 100.0))
                .addPhase("Early", buildDecimalVal(b, 10.0, 0.0, 0.0, 100.0), 0.0, 50.0)
                .addPhase("Late", buildDecimalVal(b, 30.0, 0.0, 0.0, 100.0), 50.0, 100.0)
                .buildPhaseGroup()
                .buildParameterGroup();

        b.createParameterGroup("groups", "trans_grp", "Trans Grp", ValType.SIMPLE_STRING, StringType.class)
                .createDisabler().setDefaultValue(PlusMinusType.FALSE).buildDisabler()
                .<StringType>createTransformer(ValType.SIMPLE_STRING, StringType.class)
                .setReplacement(buildStringVal(b, "REPLACED", "NONE"))
                .<StringType>configureTargetList()
                .createDefaultValues().putValue(StringType.create("ctx")).buildContainer()
                .buildOtherList()
                .buildTransformerGroup()
                .buildParameterGroup();

        var customGrp = b.createParameterGroup("groups", "custom_grp", "Custom Grp", ValType.DECIMAL, DecimalType.class);
        customGrp.createGroup(() -> {
            ConfigValImpl<DecimalType> mainVal = (ConfigValImpl<DecimalType>) buildDecimalVal(b, 9.5, 0.0, 0.0, 20.0);
            customGrp.setGroup(new ConfigParGroupImpl<>(customGrp.name, null, Pair.of(new DisplayName("main", "Main"), mainVal), null, null) {
                @Override
                public DecimalType getMainValue() {
                    return getConfigVal().getValue();
                }
            });
            return customGrp;
        }).buildGroup();
        customGrp.buildParameterGroup();

        // --- Секция ограничений ---
        b.createSection(null, "constr_dis_driver", "Driver Section")
                .createDisabler()
                .setDefaultValue(PlusMinusType.FALSE)
                .addConfigureValue("off", "Off", PlusMinusType.FALSE)
                .addConfigureValue("on", "On", PlusMinusType.TRUE)
                .buildDisabler()
                .buildSection();

        b.createSection(null, "constr", "Constraints").buildSection();

        b.createParameter("constr", "driver_num", "Driver Num")
                .createInteger().setDefaultValue(IntegralType.create(5))
                .addValidRange(IntegralType.create(0), IntegralType.create(500)).buildInteger().buildParameter();
        b.createParameter("constr", "driver_bool", "Driver Bool")
                .createPlusMinus().setDefaultValue(PlusMinusType.FALSE).buildPlusMinus().buildParameter();
        b.createParameter("constr", "driver_enum", "Driver Enum")
                .createEnum(Tier.class).setDefaultValue(EnumType.create(Tier.LOW)).buildEnum().buildParameter();

        b.createParameter("constr", "dis_in_range", "Dis In Range")
                .createInteger().setDefaultValue(IntegralType.create(1)).setDisabledValue(IntegralType.create(-1))
                .addConstraint(constraintBuilder().setDisabledType("constr.driver_num").setNumberType()
                        .setConditionRange(new RangeContainer<>(Range.of(IntegralType.create(10), IntegralType.create(20)))))
                .buildInteger().buildParameter();

        b.createParameter("constr", "dis_less_3", "Dis Less 3")
                .createInteger().setDefaultValue(IntegralType.create(1)).setDisabledValue(IntegralType.create(-1))
                .addConstraint(constraintBuilder().setDisabledType("constr.driver_num").setNumberType()
                        .setConditionLess(IntegralType.create(3)))
                .buildInteger().buildParameter();

        b.createParameter("constr", "dis_rel_more", "Dis Rel More")
                .createInteger().setDefaultValue(IntegralType.create(100)).setDisabledValue(IntegralType.create(-1))
                .addConstraint(constraintBuilder().setDisabledType("constr.driver_num").setNumberType()
                        .setConditionMore())
                .buildInteger().buildParameter();

        b.createParameter("constr", "dis_if_sect_disabled", "Dis If Sect")
                .createInteger().setDefaultValue(IntegralType.create(10)).setDisabledValue(IntegralType.create(-1))
                .addConstraint(constraintBuilder().setDisabledType("constr_dis_driver").setLogicalType().setConditionDisabled())
                .buildInteger().buildParameter();

        b.createParameter("constr", "rel_less", "Rel Less")
                .createInteger().setDefaultValue(IntegralType.create(1))
                .addValidRange(IntegralType.create(0), IntegralType.create(500))
                .addConstraint(constraintBuilder().setRelationType("constr.driver_num").setNumberType().setConditionLess())
                .buildInteger().buildParameter();

        b.createParameter("constr", "rel_not_eq", "Rel Not Eq")
                .createInteger().setDefaultValue(IntegralType.create(1))
                .addValidRange(IntegralType.create(0), IntegralType.create(500))
                .setActionIfNotEqualConstraint(arith -> arith.plus(IntegralType.create(5)))
                .addConstraint(constraintBuilder().setRelationType("constr.driver_num").setNumberType().setConditionNotEqual())
                .buildInteger().buildParameter();

        b.createParameter("constr", "rel_bool_neq", "Rel Bool Neq")
                .createPlusMinus().setDefaultValue(PlusMinusType.TRUE)
                .addConstraint(constraintBuilder().setRelationType("constr.driver_bool").setLogicalType().setConditionNotEqual())
                .buildPlusMinus().buildParameter();

        b.createParameter("constr", "rel_enum_eq", "Rel Enum Eq")
                .createEnum(Tier.class).setDefaultValue(EnumType.create(Tier.LOW))
                .addConstraint(constraintBuilder().setRelationType("constr.driver_enum").setEnumType().setConditionEqual())
                .buildEnum().buildParameter();

        // --- 3-уровневая вложенность + параметры до/между/после подсекций ---
        b.createSection(null, "deep", "Deep")
                .setDisplayName(ConfigLang.RU_RU, "Глубина")
                .createDisabler().setDefaultValue(PlusMinusType.FALSE).buildDisabler()
                .buildSection();
        b.createParameter("deep", "before", "Before")
                .setDisplayName(ConfigLang.RU_RU, "До")
                .createInteger().setDefaultValue(IntegralType.create(1)).setDisabledValue(IntegralType.create(-1)).buildInteger().buildParameter();

        b.createSection("deep", "lvl1", "Level 1").buildSection();
        b.createSection("deep.lvl1", "lvl2", "Level 2").buildSection();
        b.createParameter("deep.lvl1.lvl2", "inner", "Inner")
                .createInteger().setDefaultValue(IntegralType.create(2)).setDisabledValue(IntegralType.create(-1)).buildInteger().buildParameter();

        b.createParameter("deep", "between", "Between")
                .createInteger().setDefaultValue(IntegralType.create(3)).setDisabledValue(IntegralType.create(-1)).buildInteger().buildParameter();

        b.createSection("deep", "lvl1_b", "Level 1 B").buildSection();
        b.createParameter("deep.lvl1_b", "leaf", "Leaf")
                .createInteger().setDefaultValue(IntegralType.create(4)).setDisabledValue(IntegralType.create(-1)).buildInteger().buildParameter();

        b.createParameter("deep", "after", "After")
                .createInteger().setDefaultValue(IntegralType.create(5)).setDisabledValue(IntegralType.create(-1)).buildInteger().buildParameter();

        // --- Стороны и состояния ---
        b.createSection(null, "sides", "Sides")
                .setSide(ConfigSide.COMMON)
                .markDeprecated()
                .buildSection();
        b.createParameter("sides", "client_only", "Client Only")
                .setSide(ConfigSide.CLIENT).markExperimental()
                .createInteger().setDefaultValue(IntegralType.create(10)).buildInteger().buildParameter();
        b.createParameter("sides", "server_only", "Server Only")
                .setSide(ConfigSide.SERVER).markUnused()
                .createInteger().setDefaultValue(IntegralType.create(20)).buildInteger().buildParameter();
        b.createParameter("sides", "synced_val", "Synced Val")
                .setSide(ConfigSide.SYNCED)
                .createInteger().setDefaultValue(IntegralType.create(30)).buildInteger().buildParameter();
        b.createParameter("sides", "common_inherited", "Common Inherited")
                .createInteger().setDefaultValue(IntegralType.create(40)).buildInteger().buildParameter();

        return b.buildConfig();
    }
}