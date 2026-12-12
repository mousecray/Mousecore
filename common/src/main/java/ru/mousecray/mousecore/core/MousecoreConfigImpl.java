/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.core;

import ru.mousecray.mousecore.api.anno.FieldsAreNonnullByDefault;
import ru.mousecray.mousecore.api.arch.MousecoreConfig;
import ru.mousecray.mousecore.api.config.MouseConfig;
import ru.mousecray.mousecore.api.config.utils.ConfigLang;
import ru.mousecray.mousecore.api.config.utils.Constraint;
import ru.mousecray.mousecore.api.config.val.logic.ConfigValPlusMinus;
import ru.mousecray.mousecore.api.customtype.values.logic.PlusMinusType;
import ru.mousecray.mousecore.api.log.MouseLogger;
import ru.mousecray.mousecore.api.utils.MouseStaticData;

@FieldsAreNonnullByDefault
public class MousecoreConfigImpl extends MousecoreConfig {
    public final ConfigValPlusMinus BLOCK_STATE_CACHE;
    public final ConfigValPlusMinus BLOCK_STATE_CACHE_DATA;
    public final ConfigValPlusMinus ITEM_STATE_CACHE;
    public final ConfigValPlusMinus ITEM_STATE_CACHE_DATA;
    public final ConfigValPlusMinus ENTITY_STATE_CACHE;
    public final ConfigValPlusMinus ENTITY_STATE_CACHE_DATA;
    public final ConfigValPlusMinus EFFECT_STATE_CACHE;
    public final ConfigValPlusMinus EFFECT_STATE_CACHE_DATA;
    public final ConfigValPlusMinus ENCHANTMENT_STATE_CACHE;
    public final ConfigValPlusMinus ENCHANTMENT_STATE_CACHE_DATA;

    public final ConfigValPlusMinus COLORED_LOGS;

    public final ConfigValPlusMinus GUI_DEBUG_CONTAINERS_PAD;
    public final ConfigValPlusMinus GUI_DEBUG_CONTAINERS_LEGEND;
    public final ConfigValPlusMinus GUI_DEBUG_CONTAINERS_SIZE;
    public final ConfigValPlusMinus GUI_DEBUG_CONTAINERS_LAYOUT;

    @SuppressWarnings("DataFlowIssue")
    public MousecoreConfigImpl(MouseLogger logger) {
        super(2, MouseStaticData.MOUSECORE_MOD_ID, MouseStaticData.MOUSECORE_MOD_ID, logger);

        BLOCK_STATE_CACHE = getInternal().getBooleanVal(Const.PAR_CACHE_BLOCK_STATE);
        BLOCK_STATE_CACHE_DATA = getInternal().getBooleanVal(Const.PAR_CACHE_BLOCK_STATE_DATA);

        ITEM_STATE_CACHE = getInternal().getBooleanVal(Const.PAR_CACHE_ITEM_STATE);
        ITEM_STATE_CACHE_DATA = getInternal().getBooleanVal(Const.PAR_CACHE_ITEM_STATE_DATA);

        ENTITY_STATE_CACHE = getInternal().getBooleanVal(Const.PAR_CACHE_ENTITY_STATE);
        ENTITY_STATE_CACHE_DATA = getInternal().getBooleanVal(Const.PAR_CACHE_ENTITY_STATE_DATA);

        EFFECT_STATE_CACHE = getInternal().getBooleanVal(Const.PAR_CACHE_EFFECT_STATE);
        EFFECT_STATE_CACHE_DATA = getInternal().getBooleanVal(Const.PAR_CACHE_EFFECT_STATE_DATA);

        ENCHANTMENT_STATE_CACHE = getInternal().getBooleanVal(Const.PAR_CACHE_ENCHANTMENT_STATE);
        ENCHANTMENT_STATE_CACHE_DATA = getInternal().getBooleanVal(Const.PAR_CACHE_ENCHANTMENT_STATE_DATA);

        GUI_DEBUG_CONTAINERS_PAD = getInternal().getBooleanVal(Const.PAR_DEBUG_GUI_CONTAINERS_PAD);
        GUI_DEBUG_CONTAINERS_LEGEND = getInternal().getBooleanVal(Const.PAR_DEBUG_GUI_CONTAINERS_LEGEND);
        GUI_DEBUG_CONTAINERS_SIZE = getInternal().getBooleanVal(Const.PAR_DEBUG_GUI_CONTAINERS_SIZE);
        GUI_DEBUG_CONTAINERS_LAYOUT = getInternal().getBooleanVal(Const.PAR_DEBUG_GUI_CONTAINERS_LAYOUT);

        COLORED_LOGS = getInternal().getBooleanVal(Const.PAR_COLORED_LOGS);

        getInternal().load();
        getInternal().save(false).waitResult();

        logger.setColorFilter(COLORED_LOGS::isTrue);
        logger.flushBuffer();
    }

    @Override
    protected MouseConfig setupStructure(String modId, String folderName, MouseLogger logger) {
        return MouseConfig
                //@formatter:off
        .create(modId, Const.FILE_GENERAL_NAME, folderName, logger)
            .setAutoDisable()
            .setSchemaVersion(CONFIG_VERSION)

            .createDictionary()
                .setDefaults()
            .buildDictionary()

            /* SECTIONS */
            .createSection(null, Const.SECT_CACHE_NAME, "Cache")
                .setDisplayName(ConfigLang.RU_RU, "Кэширование")
                .setComment("Global settings for caching Mousecore state wrappers and their computed Minecraft properties.")
                .setComment(ConfigLang.RU_RU, "Глобальные настройки кэширования обёрток состояний Mousecore и их вычисляемых свойств Minecraft.")
                .createDisabler()
                .buildDisabler()
            .buildSection()

            .createSection(null, Const.SECT_DEBUG_NAME, "Debug")
                .setDisplayName(ConfigLang.RU_RU, "Отладка")
                .setComment("Debugging settings for Mousecore systems.")
                .setComment(ConfigLang.RU_RU, "Настройки отладки для систем Mousecore.")
                .createDisabler()
                .buildDisabler()
            .buildSection()

            .createSection(null, Const.SECT_LOGGER_NAME, "Logger")
                .setDisplayName(ConfigLang.RU_RU, "Логгер")
                .setComment("Logging settings for mods using Mousecore.")
                .setComment(ConfigLang.RU_RU, "Настройки логирования для модов использующих Mousecore.")
                .createDisabler()
                .buildDisabler()
            .buildSection()

            /* SUB-SECTIONS */
            .createSection(Const.SECT_CACHE, Const.SECT_CACHE_BLOCK_STATE_NAME, "BlockState")
                .setDisplayName(ConfigLang.RU_RU, "Состояния блоков (BlockState)")
                .setComment("Caching settings for MouseBlockState wrappers and block properties (hardness, shapes, tags, etc.).")
                .setComment(ConfigLang.RU_RU, "Настройки кэширования обёрток MouseBlockState и свойств блоков (прочность, коллизия, теги и т.д.).")
                .createDisabler()
                .buildDisabler()
            .buildSection()

            .createSection(Const.SECT_CACHE, Const.SECT_CACHE_ITEM_STATE_NAME, "ItemState")
                .setDisplayName(ConfigLang.RU_RU, "Состояния предметов (ItemState)")
                .setComment("Caching settings for MouseItemState wrappers and item properties.")
                .setComment(ConfigLang.RU_RU, "Настройки кэширования обёрток MouseItemState и свойств предметов.")
                .createDisabler()
                .buildDisabler()
            .buildSection()

            .createSection(Const.SECT_CACHE, Const.SECT_CACHE_ENTITY_STATE_NAME, "Entity")
                .setDisplayName(ConfigLang.RU_RU, "Сущности (Entity)")
                .setComment("Caching settings for MouseEntityState wrappers and entity type properties.")
                .setComment(ConfigLang.RU_RU, "Настройки кэширования обёрток MouseEntityState и свойств типов сущностей.")
                .createDisabler()
                .buildDisabler()
            .buildSection()

            .createSection(Const.SECT_CACHE, Const.SECT_CACHE_EFFECT_STATE_NAME, "PotionEffect")
                .setDisplayName(ConfigLang.RU_RU, "Эффекты зелий (PotionEffect)")
                .setComment("Caching settings for MouseEffectState wrappers and mob effect properties.")
                .setComment(ConfigLang.RU_RU, "Настройки кэширования обёрток MouseEffectState и свойств эффектов зелий.")
                .createDisabler()
                .buildDisabler()
            .buildSection()

            .createSection(Const.SECT_CACHE, Const.SECT_CACHE_ENCHANTMENT_STATE_NAME, "Enchantment")
                .setDisplayName(ConfigLang.RU_RU, "Зачарования (Enchantment)")
                .setComment("Caching settings for MouseEnchantmentState wrappers and enchantment properties.")
                .setComment(ConfigLang.RU_RU, "Настройки кэширования обёрток MouseEnchantmentState и свойств зачарований.")
                .createDisabler()
                .buildDisabler()
            .buildSection()

            .createSection(Const.SECT_DEBUG, Const.SECT_DEBUG_GUI_NAME, "Gui")
                .setDisplayName(ConfigLang.RU_RU, "Gui")
                .setComment("Debug settings for Mousecore gui.")
                .setComment(ConfigLang.RU_RU, "Настройки отладки для Mousecore gui.")
                .createDisabler()
                .buildDisabler()
            .buildSection()

            /* PARAMETERS */
            .createParameter(Const.SECT_CACHE_BLOCK_STATE, Const.PAR_CACHE_BLOCK_STATE_NAME, "BlockState Cache")
                .setDisplayName(ConfigLang.RU_RU, "Кэш обёрток BlockState")
                .setComment("Reuses MouseBlockState instances via a soft-reference cache instead of allocating a new wrapper every time.")
                .setComment(ConfigLang.RU_RU, "Переиспользует экземпляры MouseBlockState через кэш мягких ссылок вместо создания нового объекта при каждом вызове.")
                .createPlusMinus()
                .buildPlusMinus()
            .buildParameter()

            .createParameter(Const.SECT_CACHE_BLOCK_STATE, Const.PAR_CACHE_BLOCK_STATE_DATA_NAME, "BlockState Data Cache")
                .setDisplayName(ConfigLang.RU_RU, "Кэш данных BlockState")
                .setComment("Lazily caches computed block properties (air, leaves, hardness, shapes, etc.) inside each MouseBlockState instance.")
                .setComment(ConfigLang.RU_RU, "Лениво кэширует вычисляемые свойства блока (прочность, форма, теги и т.д.) внутри каждого экземпляра MouseBlockState.")
                .createPlusMinus()
                .buildPlusMinus()
            .buildParameter()

            .createParameter(Const.SECT_CACHE_ITEM_STATE, Const.PAR_CACHE_ITEM_STATE_NAME, "ItemState Cache")
                .setDisplayName(ConfigLang.RU_RU, "Кэш обёрток ItemState")
                .setComment("Reuses MouseItemState instances via a soft-reference cache instead of allocating a new wrapper every time.")
                .setComment(ConfigLang.RU_RU, "Переиспользует экземпляры MouseItemState через кэш мягких ссылок вместо создания нового объекта при каждом вызове.")
                .createPlusMinus()
                .buildPlusMinus()
            .buildParameter()

            .createParameter(Const.SECT_CACHE_ITEM_STATE, Const.PAR_CACHE_ITEM_STATE_DATA_NAME, "ItemState Data Cache")
                .setDisplayName(ConfigLang.RU_RU, "Кэш данных ItemState")
                .setComment("Lazily caches computed item properties inside each MouseItemState instance.")
                .setComment(ConfigLang.RU_RU, "Лениво кэширует вычисляемые свойства предмета внутри каждого экземпляра MouseItemState.")
                .createPlusMinus()
                .buildPlusMinus()
            .buildParameter()

            .createParameter(Const.SECT_CACHE_ENTITY_STATE, Const.PAR_CACHE_ENTITY_STATE_NAME, "Entity Cache")
                .setDisplayName(ConfigLang.RU_RU, "Кэш обёрток Entity")
                .setComment("Reuses MouseEntityState instances via a soft-reference cache instead of allocating a new wrapper every time.")
                .setComment(ConfigLang.RU_RU, "Переиспользует экземпляры MouseEntityState через кэш мягких ссылок вместо создания нового объекта при каждом вызове.")
                .createPlusMinus()
                .buildPlusMinus()
            .buildParameter()

            .createParameter(Const.SECT_CACHE_ENTITY_STATE, Const.PAR_CACHE_ENTITY_STATE_DATA_NAME, "Entity Data Cache")
                .setDisplayName(ConfigLang.RU_RU, "Кэш данных Entity")
                .setComment("Lazily caches computed entity type properties inside each MouseEntityState instance.")
                .setComment(ConfigLang.RU_RU, "Лениво кэширует вычисляемые свойства сущности внутри каждого экземпляра MouseEntityState.")
                .createPlusMinus()
                .buildPlusMinus()
            .buildParameter()

            .createParameter(Const.SECT_CACHE_EFFECT_STATE, Const.PAR_CACHE_EFFECT_STATE_NAME, "PotionEffect Cache")
                .setDisplayName(ConfigLang.RU_RU, "Кэш обёрток PotionEffect")
                .setComment("Reuses MouseEffectState instances via a soft-reference cache instead of allocating a new wrapper every time.")
                .setComment(ConfigLang.RU_RU, "Переиспользует экземпляры MouseEffectState через кэш мягких ссылок вместо создания нового объекта при каждом вызове.")
                .createPlusMinus()
                .buildPlusMinus()
            .buildParameter()

            .createParameter(Const.SECT_CACHE_EFFECT_STATE, Const.PAR_CACHE_EFFECT_STATE_DATA_NAME, "PotionEffect Data Cache")
                .setDisplayName(ConfigLang.RU_RU, "Кэш данных PotionEffect")
                .setComment("Lazily caches computed mob effect properties inside each MouseEffectState instance.")
                .setComment(ConfigLang.RU_RU, "Лениво кэширует вычисляемые свойства эффекта зелья внутри каждого экземпляра MouseEffectState.")
                .createPlusMinus()
                .buildPlusMinus()
            .buildParameter()

            .createParameter(Const.SECT_CACHE_ENCHANTMENT_STATE, Const.PAR_CACHE_ENCHANTMENT_STATE_NAME, "Enchantment Cache")
                .setDisplayName(ConfigLang.RU_RU, "Кэш обёрток Enchantment")
                .setComment("Reuses MouseEnchantmentState instances via a soft-reference cache instead of allocating a new wrapper every time.")
                .setComment(ConfigLang.RU_RU, "Переиспользует экземпляры MouseEnchantmentState через кэш мягких ссылок вместо создания нового объекта при каждом вызове.")
                .createPlusMinus()
                .buildPlusMinus()
            .buildParameter()

            .createParameter(Const.SECT_CACHE_ENCHANTMENT_STATE, Const.PAR_CACHE_ENCHANTMENT_STATE_DATA_NAME, "Enchantment Data Cache")
                .setDisplayName(ConfigLang.RU_RU, "Кэш данных Enchantment")
                .setComment("Lazily caches computed enchantment properties inside each MouseEnchantmentState instance.")
                .setComment(ConfigLang.RU_RU, "Лениво кэширует вычисляемые свойства зачарования внутри каждого экземпляра MouseEnchantmentState.")
                .createPlusMinus()
                .buildPlusMinus()
            .buildParameter()

            .createParameter(Const.SECT_DEBUG_GUI, Const.PAR_DEBUG_GUI_CONTAINERS_PAD_NAME, "Borders")
                .setDisplayName(ConfigLang.RU_RU, "Границы")
                .setComment("Colored borders, padding and margins in Mousecore gui containers and elements.")
                .setComment(ConfigLang.RU_RU, "Раскраска границ, отступов и полей в gui-контейнерах и gui-элементах Mousecore.")
                .createPlusMinus()
                    .setDefaultValue(PlusMinusType.FALSE)
                .buildPlusMinus()
            .buildParameter()

            .createParameter(Const.SECT_DEBUG_GUI, Const.PAR_DEBUG_GUI_CONTAINERS_LEGEND_NAME, "Legend")
                .setDisplayName(ConfigLang.RU_RU, "Легенда")
                .setComment("Display a legend with color values for borders and padding in Mousecore gui containers and gui elements.")
                .setComment(ConfigLang.RU_RU, "Отображение легенды со значениями цветов для границ и отступов в gui-контейнерах и gui-элементах Mousecore.")
                .createPlusMinus()
                    .addConstraint(Constraint.Builder.create().setDisabledType(Const.PAR_DEBUG_GUI_CONTAINERS_PAD).setLogicalType().setConditionEqual(PlusMinusType.create(false)))
                    .setDefaultValue(PlusMinusType.FALSE)
                .buildPlusMinus()
            .buildParameter()

            .createParameter(Const.SECT_DEBUG_GUI, Const.PAR_DEBUG_GUI_CONTAINERS_SIZE_NAME, "Dimensions and coordinates")
                .setDisplayName(ConfigLang.RU_RU, "Размеры и координаты")
                .setComment("Display the sizes and coordinates of Mousecore gui containers and gui elements on hover.")
                .setComment(ConfigLang.RU_RU, "Отображение размеров и координат gui-контейнеров и gui-элементов Mousecore при наведении.")
                .createPlusMinus()
                    .setDefaultValue(PlusMinusType.FALSE)
                .buildPlusMinus()
            .buildParameter()

            .createParameter(Const.SECT_DEBUG_GUI, Const.PAR_DEBUG_GUI_CONTAINERS_LAYOUT_NAME, "Layout")
                .setDisplayName(ConfigLang.RU_RU, "Компановка")
                .setComment("Displaying layout of Mousecore gui containers and gui elements on hover.")
                .setComment(ConfigLang.RU_RU, "Отображение компановки gui-контейнеров и gui-элементов Mousecore при наведении.")
                .createPlusMinus()
                    .setDefaultValue(PlusMinusType.FALSE)
                .buildPlusMinus()
            .buildParameter()

            .createParameter(Const.SECT_LOGGER, Const.PAR_COLORED_LOGS_NAME, "Colored Logs")
                .setDisplayName(ConfigLang.RU_RU, "Цветные логи")
                .setComment("Using special characters for coloring lines when logging. Incompatible with some consoles.")
                .setComment(ConfigLang.RU_RU, "Использование спец. символов для окрашивания строк при логировании. Несовместимо с некоторыми консолями.")
                .createPlusMinus()
                .buildPlusMinus()
            .buildParameter()
        .buildConfig();
        //@formatter:on
    }

    @Override public MouseConfig getInternal() { return internal; }

    private static class Const {
        static final String FILE_GENERAL_NAME = "general";

        static final String SECT_CACHE_NAME                   = "cache";
        static final String SECT_CACHE_BLOCK_STATE_NAME       = "cacheBlockState";
        static final String SECT_CACHE_ITEM_STATE_NAME        = "cacheItemState";
        static final String SECT_CACHE_ENTITY_STATE_NAME      = "cacheEntityState";
        static final String SECT_CACHE_EFFECT_STATE_NAME      = "cacheEffectState";
        static final String SECT_CACHE_ENCHANTMENT_STATE_NAME = "cacheEnchantmentState";
        static final String SECT_DEBUG_NAME                   = "debug";
        static final String SECT_DEBUG_GUI_NAME               = "debugGui";
        static final String SECT_LOGGER_NAME                  = "logger";

        static final String PAR_CACHE_BLOCK_STATE_NAME            = "blockStateCache";
        static final String PAR_CACHE_BLOCK_STATE_DATA_NAME       = "blockStateCacheData";
        static final String PAR_CACHE_ITEM_STATE_NAME             = "itemStateCache";
        static final String PAR_CACHE_ITEM_STATE_DATA_NAME        = "itemStateCacheData";
        static final String PAR_CACHE_ENTITY_STATE_NAME           = "entityStateCache";
        static final String PAR_CACHE_ENTITY_STATE_DATA_NAME      = "entityStateCacheData";
        static final String PAR_CACHE_EFFECT_STATE_NAME           = "effectStateCache";
        static final String PAR_CACHE_EFFECT_STATE_DATA_NAME      = "effectStateCacheData";
        static final String PAR_CACHE_ENCHANTMENT_STATE_NAME      = "enchantmentStateCache";
        static final String PAR_CACHE_ENCHANTMENT_STATE_DATA_NAME = "enchantmentStateCacheData";
        static final String PAR_DEBUG_GUI_CONTAINERS_PAD_NAME     = "guiDebugContainersPad";
        static final String PAR_DEBUG_GUI_CONTAINERS_LEGEND_NAME  = "guiDebugContainersLegend";
        static final String PAR_DEBUG_GUI_CONTAINERS_SIZE_NAME    = "guiDebugContainersSize";
        static final String PAR_DEBUG_GUI_CONTAINERS_LAYOUT_NAME  = "guiDebugContainersLayout";
        static final String PAR_COLORED_LOGS_NAME                 = "coloredLogs";

        static final String SECT_CACHE  = SECT_CACHE_NAME;
        static final String SECT_DEBUG  = SECT_DEBUG_NAME;
        static final String SECT_LOGGER = SECT_LOGGER_NAME;

        static final String SECT_CACHE_BLOCK_STATE       = SECT_CACHE + "." + SECT_CACHE_BLOCK_STATE_NAME;
        static final String SECT_CACHE_ITEM_STATE        = SECT_CACHE + "." + SECT_CACHE_ITEM_STATE_NAME;
        static final String SECT_CACHE_ENTITY_STATE      = SECT_CACHE + "." + SECT_CACHE_ENTITY_STATE_NAME;
        static final String SECT_CACHE_EFFECT_STATE      = SECT_CACHE + "." + SECT_CACHE_EFFECT_STATE_NAME;
        static final String SECT_CACHE_ENCHANTMENT_STATE = SECT_CACHE + "." + SECT_CACHE_ENCHANTMENT_STATE_NAME;
        static final String SECT_DEBUG_GUI               = SECT_DEBUG + "." + SECT_DEBUG_GUI_NAME;

        static final String PAR_CACHE_BLOCK_STATE            = SECT_CACHE_BLOCK_STATE + "." + PAR_CACHE_BLOCK_STATE_NAME;
        static final String PAR_CACHE_BLOCK_STATE_DATA       = SECT_CACHE_BLOCK_STATE + "." + PAR_CACHE_BLOCK_STATE_DATA_NAME;
        static final String PAR_CACHE_ITEM_STATE             = SECT_CACHE_ITEM_STATE + "." + PAR_CACHE_ITEM_STATE_NAME;
        static final String PAR_CACHE_ITEM_STATE_DATA        = SECT_CACHE_ITEM_STATE + "." + PAR_CACHE_ITEM_STATE_DATA_NAME;
        static final String PAR_CACHE_ENTITY_STATE           = SECT_CACHE_ENTITY_STATE + "." + PAR_CACHE_ENTITY_STATE_NAME;
        static final String PAR_CACHE_ENTITY_STATE_DATA      = SECT_CACHE_ENTITY_STATE + "." + PAR_CACHE_ENTITY_STATE_DATA_NAME;
        static final String PAR_CACHE_EFFECT_STATE           = SECT_CACHE_EFFECT_STATE + "." + PAR_CACHE_EFFECT_STATE_NAME;
        static final String PAR_CACHE_EFFECT_STATE_DATA      = SECT_CACHE_EFFECT_STATE + "." + PAR_CACHE_EFFECT_STATE_DATA_NAME;
        static final String PAR_CACHE_ENCHANTMENT_STATE      = SECT_CACHE_ENCHANTMENT_STATE + "." + PAR_CACHE_ENCHANTMENT_STATE_NAME;
        static final String PAR_CACHE_ENCHANTMENT_STATE_DATA = SECT_CACHE_ENCHANTMENT_STATE + "." + PAR_CACHE_ENCHANTMENT_STATE_DATA_NAME;

        static final String PAR_DEBUG_GUI_CONTAINERS_PAD    = SECT_DEBUG_GUI + "." + PAR_DEBUG_GUI_CONTAINERS_PAD_NAME;
        static final String PAR_DEBUG_GUI_CONTAINERS_LEGEND = SECT_DEBUG_GUI + "." + PAR_DEBUG_GUI_CONTAINERS_LEGEND_NAME;
        static final String PAR_DEBUG_GUI_CONTAINERS_SIZE   = SECT_DEBUG_GUI + "." + PAR_DEBUG_GUI_CONTAINERS_SIZE_NAME;
        static final String PAR_DEBUG_GUI_CONTAINERS_LAYOUT = SECT_DEBUG_GUI + "." + PAR_DEBUG_GUI_CONTAINERS_LAYOUT_NAME;

        static final String PAR_COLORED_LOGS = SECT_LOGGER + "." + PAR_COLORED_LOGS_NAME;
    }
}