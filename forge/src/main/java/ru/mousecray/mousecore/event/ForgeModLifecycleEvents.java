/*******************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 ******************************************************************************/

package ru.mousecray.mousecore.event;

import net.minecraft.core.registries.Registries;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLLoadCompleteEvent;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegisterEvent;
import ru.mousecray.mousecore.api.arch.loader.common.*;
import ru.mousecray.mousecore.arch.ctx.common.*;
import ru.mousecray.mousecore.core.arch.content.MouseTabManager;
import ru.mousecray.mousecore.core.arch.load.MouseAutoRegister;
import ru.mousecray.mousecore.core.arch.load.MouseLoadProgress;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;
import java.util.function.Supplier;

public final class ForgeModLifecycleEvents {
    private static final List<ModEntry<MouseBlockLoader>>       BLOCK_LOADERS   = new CopyOnWriteArrayList<>();
    private static final List<ModEntry<MouseItemLoader>>        ITEM_LOADERS    = new CopyOnWriteArrayList<>();
    private static final List<ModEntry<MouseEntityLoader>>      ENTITY_LOADERS  = new CopyOnWriteArrayList<>();
    private static final List<ModEntry<MouseSoundLoader>>       SOUND_LOADERS   = new CopyOnWriteArrayList<>();
    private static final List<ModEntry<MouseEffectLoader>>      EFFECT_LOADERS  = new CopyOnWriteArrayList<>();
    private static final List<ModEntry<MouseCreativeTabLoader>> TAB_LOADERS     = new CopyOnWriteArrayList<>();
    private static final List<ModEntry<MouseMenuLoader>>        MENU_LOADERS    = new CopyOnWriteArrayList<>();
    private static final List<ModEntry<MouseTriggerLoader>>     TRIGGER_LOADERS = new CopyOnWriteArrayList<>();

    private static final List<Consumer<RegisterEvent>> PENDING_BLOCK_ITEMS = new CopyOnWriteArrayList<>();
    private static final List<Consumer<RegisterEvent>> PENDING_POTIONS     = new CopyOnWriteArrayList<>();

    private static boolean tabsFinalized = false;

    public static void queueBlocks(String modId, Supplier<MouseBlockLoader> s)     { BLOCK_LOADERS.add(new ModEntry<>(modId, s)); }
    public static void queueItems(String modId, Supplier<MouseItemLoader> s)       { ITEM_LOADERS.add(new ModEntry<>(modId, s)); }
    public static void queueEntities(String modId, Supplier<MouseEntityLoader> s)  { ENTITY_LOADERS.add(new ModEntry<>(modId, s)); }
    public static void queueSounds(String modId, Supplier<MouseSoundLoader> s)     { SOUND_LOADERS.add(new ModEntry<>(modId, s)); }
    public static void queueEffects(String modId, Supplier<MouseEffectLoader> s)   { EFFECT_LOADERS.add(new ModEntry<>(modId, s)); }
    public static void queueTabs(String modId, Supplier<MouseCreativeTabLoader> s) { TAB_LOADERS.add(new ModEntry<>(modId, s)); }
    public static void queueMenus(String modId, Supplier<MouseMenuLoader> s)       { MENU_LOADERS.add(new ModEntry<>(modId, s)); }
    public static void queueTriggers(String modId, Supplier<MouseTriggerLoader> s) { TRIGGER_LOADERS.add(new ModEntry<>(modId, s)); }


    private static void tryFinalizeTabs() {
        if (ITEM_LOADERS.isEmpty() && PENDING_BLOCK_ITEMS.isEmpty() && TAB_LOADERS.isEmpty()) {
            MouseTabManager.finalizeTabs();
            tabsFinalized = true;
        }
    }

    @SubscribeEvent
    public void onRegister(RegisterEvent event) {
        if (event.getRegistryKey().equals(ForgeRegistries.Keys.BLOCKS)) {
            for (var entry : BLOCK_LOADERS) {
                MouseBlockLoader loader = entry.supplier().get();
                if (loader != null) {
                    ForgeBlockContext ctx = new ForgeBlockContext(entry.modId(), event, PENDING_BLOCK_ITEMS);
                    loader.create(ctx);
                    MouseAutoRegister.blocks(ctx, loader);
                }
            }
            BLOCK_LOADERS.clear();
        } else if (event.getRegistryKey().equals(ForgeRegistries.Keys.ITEMS)) {
            for (var action : PENDING_BLOCK_ITEMS) action.accept(event);
            PENDING_BLOCK_ITEMS.clear();

            for (var entry : ITEM_LOADERS) {
                MouseItemLoader loader = entry.supplier().get();
                if (loader != null) {
                    ForgeItemContext ctx = new ForgeItemContext(entry.modId(), event);
                    loader.create(ctx);
                    MouseAutoRegister.items(ctx, loader);
                }
            }
            ITEM_LOADERS.clear();
            tryFinalizeTabs();
        } else if (event.getRegistryKey().equals(ForgeRegistries.Keys.ENTITY_TYPES)) {
            for (var entry : ENTITY_LOADERS) {
                MouseEntityLoader loader = entry.supplier().get();
                if (loader != null) {
                    ForgeEntityContext ctx = new ForgeEntityContext(entry.modId(), event);
                    loader.create(ctx);
                    MouseAutoRegister.entities(ctx, loader);
                }
            }
            ENTITY_LOADERS.clear();
        } else if (event.getRegistryKey().equals(ForgeRegistries.Keys.SOUND_EVENTS)) {
            for (var entry : SOUND_LOADERS) {
                MouseSoundLoader loader = entry.supplier().get();
                if (loader != null) {
                    ForgeSoundContext ctx = new ForgeSoundContext(entry.modId(), event);
                    loader.create(ctx);
                    MouseAutoRegister.sounds(ctx, loader);
                }
            }
            SOUND_LOADERS.clear();
        } else if (event.getRegistryKey().equals(ForgeRegistries.Keys.MOB_EFFECTS)) {
            for (var entry : EFFECT_LOADERS) {
                MouseEffectLoader loader = entry.supplier().get();
                if (loader != null) {
                    ForgeEffectContext ctx = new ForgeEffectContext(entry.modId(), event, PENDING_POTIONS);
                    loader.create(ctx);
                    MouseAutoRegister.effects(ctx, loader);
                }
            }
            EFFECT_LOADERS.clear();
        } else if (event.getRegistryKey().equals(ForgeRegistries.Keys.POTIONS)) {
            for (var action : PENDING_POTIONS) action.accept(event);
            PENDING_POTIONS.clear();
        } else if (event.getRegistryKey().equals(Registries.CREATIVE_MODE_TAB)) {
            for (var entry : TAB_LOADERS) {
                MouseCreativeTabLoader loader = entry.supplier().get();
                if (loader != null) {
                    ForgeCreativeTabContext ctx = new ForgeCreativeTabContext(entry.modId(), event);
                    loader.create(ctx);
                    MouseAutoRegister.creativeTabs(ctx, loader);
                }
            }
            TAB_LOADERS.clear();
            tryFinalizeTabs();
        } else if (event.getRegistryKey().equals(ForgeRegistries.Keys.MENU_TYPES)) {
            for (var entry : MENU_LOADERS) {
                MouseMenuLoader loader = entry.supplier().get();
                if (loader != null) {
                    loader.create(new ForgeMenuContext(entry.modId(), event));
                }
            }
            MENU_LOADERS.clear();
        }
    }

    @SubscribeEvent
    public void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            for (var entry : TRIGGER_LOADERS) {
                MouseTriggerLoader loader = entry.supplier().get();
                if (loader != null) {
                    ForgeTriggerContext ctx = new ForgeTriggerContext(entry.modId());
                    loader.create(ctx);
                    MouseAutoRegister.triggers(ctx, loader);
                }
            }
            TRIGGER_LOADERS.clear();
        });
    }

    @SubscribeEvent
    public void onLoadComplete(FMLLoadCompleteEvent event) {
        if (!tabsFinalized) {
            MouseTabManager.finalizeTabs();
            tabsFinalized = true;
        }
        MouseLoadProgress.finishAllMods();
    }

    private record ModEntry<T>(String modId, Supplier<T> supplier) { }
}