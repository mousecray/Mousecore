/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.config;

import ru.mousecray.mousecore.api.config.io.ConfigIOResultType;
import ru.mousecray.mousecore.api.config.utils.ConfigLang;
import ru.mousecray.mousecore.api.config.utils.ConfigState;
import ru.mousecray.mousecore.api.customtype.values.number.IntegralType;
import ru.mousecray.mousecore.api.customtype.values.other.StringType;
import ru.mousecray.mousecore.core.config.MouseConfigImpl;
import ru.mousecray.mousecore.core.config.build.MouseConfigBuilderImpl;
import ru.mousecray.mousecore.core.config.migration.ConfigBackupManager;
import ru.mousecray.mousecore.core.config.migration.ConfigStructureMeta;
import ru.mousecray.mousecore.core.config.parser.MocParser;
import ru.mousecray.mousecore.core.config.parser.ast.MocDocumentNode;
import ru.mousecray.mousecore.core.config.parser.ast.MocParameterNode;
import ru.mousecray.mousecore.core.config.parser.ast.MocSectionNode;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

import static ru.mousecray.mousecore.config.TestHarness.*;

@SuppressWarnings({ "ResultOfMethodCallIgnored", "DataFlowIssue", "RedundantThrows" })
public final class MigrationAndParserResilienceTest {

    private static final String NAME = "migration_v3_test";

    public static void run() throws Exception {
        ensureBootstrap();

        section("Multi-step Migration v1 -> v2 -> v3 + Backups + NEW flag dismissal", () -> {
            File mocFile   = new File(TEST_DIR, NAME + ".moc");
            File backupDir = ConfigBackupManager.getBackupDir(new File(".", TEST_DIR), NAME);
            File metaFile  = ConfigStructureMeta.getMetaFile(new File(".", TEST_DIR), NAME);

            if (mocFile.exists()) mocFile.delete();
            if (metaFile.exists()) metaFile.delete();

            // 1. Сохраняем v1 и имитируем правку пользователем
            MouseConfigImpl v1 = buildV1();
            assertEquals(ConfigIOResultType.SUCCESS, v1.saveInternal(false).getType(), "v1 save failed");

            String v1Text = Files.readString(mocFile.toPath(), StandardCharsets.UTF_8)
                    .replace("● Old Key → 10", "● Old Key → 25")
                    .replace("● Scale → 2", "● Scale → 4");
            Files.writeString(mocFile.toPath(), v1Text, StandardCharsets.UTF_8);

            // Загружаем v1 один раз, чтобы зафиксировалась meta.bin версии 1
            MouseConfigImpl v1Loaded = buildV1();
            assertEquals(ConfigIOResultType.SUCCESS, v1Loaded.loadInternal().getType(), "v1 load failed");
            assertTrue(metaFile.exists(), "meta.bin must exist after first load");

            // 2. Грузим v1-файл в схему v3 (должна пройти цепочка v1 -> v2 -> v3!)
            MouseConfigImpl v3 = buildV3();
            assertEquals(ConfigIOResultType.SUCCESS, v3.loadInternal().getType(), "v1->v3 migration load failed");

            assertEquals(25, v3.getIntegerVal("core.final_key").getInt(), "v1->v2->v3 double rename failed");
            assertEquals(400, v3.getIntegerVal("core.scale").getInt(), "v1->v2 (*10) + v2->v3 (*10) transform chain failed");
            assertEquals("injected_v3", v3.getStringVal("core.injected").getString(), "putRaw in migration failed");
            assertEquals(777, v3.getIntegerVal("core.brand_new").getInt(), "Brand new param default mismatch");

            assertTrue(v3.getIntegerVal("core.brand_new").hasState(ConfigState.NEW), "Brand new param must have NEW state");
            assertFalse(v3.getIntegerVal("core.final_key").hasState(ConfigState.NEW), "Renamed param must NOT be NEW");

            // Проверяем, что создался бэкап v1
            File[] backups = backupDir.listFiles((d, n) -> n.startsWith(NAME + "_v1_") && n.endsWith(".bak"));
            assertTrue(backups != null && backups.length >= 1, "Backup file for v1 must be created");

            // Сохраняем v3 и проверяем 🔥 в файле
            assertEquals(ConfigIOResultType.SUCCESS, v3.saveInternal(false).getType(), "v3 save failed");
            String v3Text = Files.readString(mocFile.toPath(), StandardCharsets.UTF_8);
            assertTrue(v3Text.contains("\uD83D\uDD25"), "Saved v3 file must show 🔥 badge for brand_new");

            // 3. Пользователь редактирует brand_new -> 🔥 должен сняться
            Files.writeString(mocFile.toPath(), v3Text.replace("Brand New → 777", "Brand New → 888"), StandardCharsets.UTF_8);
            MouseConfigImpl v3AfterEdit = buildV3();
            assertEquals(ConfigIOResultType.SUCCESS, v3AfterEdit.loadInternal().getType(), "v3 post-edit load failed");
            assertEquals(888, v3AfterEdit.getIntegerVal("core.brand_new").getInt(), "Edited brand_new value mismatch");
            assertFalse(v3AfterEdit.getIntegerVal("core.brand_new").hasState(ConfigState.NEW), "NEW flag must dismiss after edit");
        });

        section("MocLexer & MocParser Resilience (spaces instead of tabs, '->', missing '└'/'⟫', trailing comments, error recovery)", () -> {
            String messyMoc = """
                    ⚑ Schema Version: 1
                    🌏 en_us
                    ───────────────────────────────────────
                    
                    ■ Sect A:
                    │   ︙ Type of thing: custom comment with colon
                    │   ● Param1 -> 123
                    │   ■ SubSect:
                    │   │   ● SubParam → 456
                    │   │   ︙ trailing comment before missing corner
                    │   ● AfterMissingCorner -> 789
                    │   ◉ Grp1 -> ⟪
                    │   │   ○ Value -> 55
                    │   ● ParamAfterMissingGroupClose → 999
                    """;

            MocDocumentNode doc = new MocParser(messyMoc, null).parseDocument();
            assertEquals(1, doc.getSchemaVersion(), "Schema version parse failed");
            assertEquals("en_us", doc.getLanguageCode(), "Language parse failed");
            assertEquals(1, doc.getChildren().size(), "Expected 1 root section");

            MocSectionNode sectA = (MocSectionNode) doc.getChildren().get(0);
            assertEquals("Sect A", sectA.getName(), "Section name mismatch");

            // Внутри Sect A должны быть: Param1, SubSect, AfterMissingCorner, Grp1, ParamAfterMissingGroupClose
            assertEquals(5, sectA.getChildren().size(), "Resilient AST child count mismatch");

            MocParameterNode pAfterSub = (MocParameterNode) sectA.getChildren().get(2);
            assertEquals("AfterMissingCorner", pAfterSub.name(), "Parameter after missing '└' must still attach to Sect A");
            assertEquals("789", pAfterSub.rawValue(), "ASCII '->' value mismatch");

            MocParameterNode pAfterGrp = (MocParameterNode) sectA.getChildren().get(4);
            assertEquals("ParamAfterMissingGroupClose", pAfterGrp.name(), "Normal param after missing '⟫' must attach to Sect A");
            assertEquals("999", pAfterGrp.rawValue(), "Param after group mismatch");
        });

        section("Corrupted value recovery during bind (must keep default without crashing)", () -> {
            MouseConfigImpl cfg     = buildV1();
            File            mocFile = new File(TEST_DIR, NAME + ".moc");
            Files.writeString(mocFile.toPath(), """
                    ⚑ Schema Version: 1
                    🌏️ en_us
                    ───────────────────────────────────────
                    
                    ■ Core:
                    │	● Old Key → NOT_A_NUMBER_AT_ALL
                    │	● Scale → 99
                    └
                    """, StandardCharsets.UTF_8);

            assertEquals(ConfigIOResultType.SUCCESS, cfg.loadInternal().getType(), "Load with corrupted value should not crash");
            assertEquals(10, cfg.getIntegerVal("core.old_key").getInt(), "Corrupted value must fall back to default 10");
            assertEquals(99, cfg.getIntegerVal("core.scale").getInt(), "Valid sibling value must still load");
        });
    }

    private static MouseConfigImpl buildV1() {
        MouseConfigBuilderImpl b = MouseConfigBuilderImpl.create("testmod", NAME, TEST_DIR);
        b.setSchemaVersion(1);
        b.createDictionary(ConfigLang.EN_US).setFixedLanguage(ConfigLang.EN_US).setDefaults().buildDictionary();

        b.createSection(null, "core", "Core").buildSection();
        b.createParameter("core", "old_key", "Old Key")
                .createInteger().setDefaultValue(IntegralType.create(10)).buildInteger().buildParameter();
        b.createParameter("core", "scale", "Scale")
                .createInteger().setDefaultValue(IntegralType.create(2)).buildInteger().buildParameter();
        b.createParameter("core", "obsolete", "Obsolete")
                .createInteger().setDefaultValue(IntegralType.create(1)).buildInteger().buildParameter();

        return b.buildConfig();
    }

    private static MouseConfigImpl buildV3() {
        MouseConfigBuilderImpl b = MouseConfigBuilderImpl.create("testmod", NAME, TEST_DIR);
        b.setSchemaVersion(3);
        b.createMigration(1, 2, ctx -> {
            ctx.rename("core.old_key", "core.mid_key");
            ctx.transform("core.scale", raw -> String.valueOf(Integer.parseInt(raw.trim()) * 10));
            ctx.remove("core.obsolete");
        });
        b.createMigration(2, 3, ctx -> {
            if (ctx.has("core.mid_key")) {
                ctx.rename("core.mid_key", "core.final_key");
            }
            ctx.transform("core.scale", raw -> String.valueOf(Integer.parseInt(raw.trim()) * 10));
            ctx.putRaw("core.injected", "injected_v3");
        });
        b.createDictionary(ConfigLang.EN_US).setFixedLanguage(ConfigLang.EN_US).setDefaults().buildDictionary();

        b.createSection(null, "core", "Core").buildSection();
        b.createParameter("core", "final_key", "Final Key")
                .createInteger().setDefaultValue(IntegralType.create(10)).buildInteger().buildParameter();
        b.createParameter("core", "scale", "Scale")
                .createInteger().setDefaultValue(IntegralType.create(2)).buildInteger().buildParameter();
        b.createParameter("core", "injected", "Injected")
                .createString().setDefaultValue(StringType.create("default")).buildString().buildParameter();
        b.createParameter("core", "brand_new", "Brand New")
                .createInteger().setDefaultValue(IntegralType.create(777)).buildInteger().buildParameter();

        return b.buildConfig();
    }
}