/*******************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 ******************************************************************************/

package ru.mousecray.mousecore.core.arch.load;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.level.block.Block;
import ru.mousecray.mousecore.api.anno.SkipAutoLoad;
import ru.mousecray.mousecore.api.arch.content.MouseCreativeTab;
import ru.mousecray.mousecore.api.arch.content.MouseTrigger;
import ru.mousecray.mousecore.api.arch.ctx.common.*;
import ru.mousecray.mousecore.api.arch.loader.common.*;
import ru.mousecray.mousecore.api.arch.net.MousePacketType;
import ru.mousecray.mousecore.api.utils.MouseStrings;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.function.Supplier;

public final class MouseAutoRegister {

    private MouseAutoRegister() { }

    public static void blocks(MouseBlockContext ctx, MouseBlockLoader loader) {
        for (Field f : loader.getClass().getFields()) {
            if (!isRegistrableField(f)) continue;
            if (!Block.class.isAssignableFrom(f.getType())) continue;
            try {
                Block block = (Block) f.get(null);
                if (block == null || ctx.isRegistered(block)) continue;

                ResourceLocation id = ctx.id(MouseStrings.toSnakeCase(f.getName()));
                if (ctx.isRegistered(id)) continue;

                ctx.createBlockAndItem(id, (Supplier<Block>) () -> block);
            } catch (IllegalAccessException ignored) { }
        }
    }

    public static void items(MouseItemContext ctx, MouseItemLoader loader) {
        for (Field f : loader.getClass().getFields()) {
            if (!isRegistrableField(f)) continue;
            if (!Item.class.isAssignableFrom(f.getType())) continue;
            if (BlockItem.class.isAssignableFrom(f.getType())) continue;
            try {
                Item item = (Item) f.get(null);
                if (item == null || ctx.isRegistered(item)) continue;

                ResourceLocation id = ctx.id(MouseStrings.toSnakeCase(f.getName()));
                if (ctx.isRegistered(id)) continue;

                ctx.createItem(id, (Supplier<Item>) () -> item);
            } catch (IllegalAccessException ignored) { }
        }
    }

    @SuppressWarnings("rawtypes")
    public static void entities(MouseEntityContext ctx, MouseEntityLoader loader) {
        for (Field f : loader.getClass().getFields()) {
            if (!isRegistrableField(f)) continue;
            if (!EntityType.class.isAssignableFrom(f.getType())) continue;
            try {
                EntityType type = (EntityType) f.get(null);
                if (type == null || ctx.isRegistered(type)) continue;

                ResourceLocation id = ctx.id(MouseStrings.toSnakeCase(f.getName()));
                if (ctx.isRegistered(id)) continue;

                ctx.createEntityType(id, () -> type);
            } catch (IllegalAccessException ignored) { }
        }
    }

    public static void sounds(MouseSoundContext ctx, MouseSoundLoader loader) {
        for (Field f : loader.getClass().getFields()) {
            if (!isRegistrableField(f) || !SoundEvent.class.isAssignableFrom(f.getType())) continue;
            try {
                SoundEvent sound = (SoundEvent) f.get(null);
                if (sound == null || ctx.isRegistered(sound)) continue;

                ResourceLocation id = ctx.id(MouseStrings.toSnakeCase(f.getName()));
                if (ctx.isRegistered(id)) continue;

                ctx.createSound(id, sound);
            } catch (IllegalAccessException ignored) { }
        }
    }

    public static void effects(MouseEffectContext ctx, MouseEffectLoader loader) {
        for (Field f : loader.getClass().getFields()) {
            if (!isRegistrableField(f)) continue;
            try {
                if (MobEffect.class.isAssignableFrom(f.getType())) {
                    MobEffect effect = (MobEffect) f.get(null);
                    if (effect == null || ctx.isEffectRegistered(effect)) continue;

                    ResourceLocation id = ctx.id(MouseStrings.toSnakeCase(f.getName()));
                    if (ctx.isEffectRegistered(id)) continue;

                    ctx.createEffect(id, effect);
                } else if (Potion.class.isAssignableFrom(f.getType())) {
                    Potion potion = (Potion) f.get(null);
                    if (potion == null || ctx.isPotionRegistered(potion)) continue;

                    ResourceLocation id = ctx.id(MouseStrings.toSnakeCase(f.getName()));
                    if (ctx.isPotionRegistered(id)) continue;

                    ctx.createPotion(id, potion);
                }
            } catch (IllegalAccessException ignored) { }
        }
    }

    public static void creativeTabs(MouseCreativeTabContext ctx, MouseCreativeTabLoader loader) {
        for (Field f : loader.getClass().getFields()) {
            if (!isRegistrableField(f) || !MouseCreativeTab.class.isAssignableFrom(f.getType())) continue;
            try {
                MouseCreativeTab tab = (MouseCreativeTab) f.get(null);
                if (tab == null || ctx.isRegistered(tab)) continue;

                ResourceLocation id = ctx.id(MouseStrings.toSnakeCase(f.getName()));
                if (ctx.isRegistered(id)) continue;

                ctx.registerExisting(id, tab);
            } catch (IllegalAccessException ignored) { }
        }
    }

    public static void damageTypes(MouseDamageContext ctx, MouseDamageLoader loader) {
        for (Field f : loader.getClass().getFields()) {
            if (!isRegistrableField(f) || !DamageType.class.isAssignableFrom(f.getType())) continue;
            try {
                DamageType type = (DamageType) f.get(null);
                if (type == null || ctx.isRegistered(type)) continue;

                ResourceLocation id = ctx.id(MouseStrings.toSnakeCase(f.getName()));
                if (ctx.isRegistered(id)) continue;

                ctx.createDamageType(id, type);
            } catch (IllegalAccessException ignored) { }
        }
    }

    @SuppressWarnings({ "rawtypes" })
    public static void triggers(MouseTriggerContext ctx, MouseTriggerLoader loader) {
        for (Field f : loader.getClass().getFields()) {
            if (!isRegistrableField(f) || !MouseTrigger.class.isAssignableFrom(f.getType())) continue;
            try {
                MouseTrigger trigger = (MouseTrigger) f.get(null);
                if (trigger == null || ctx.isRegistered(trigger)) continue;

                ResourceLocation id = ctx.id(MouseStrings.toSnakeCase(f.getName()));
                if (ctx.isRegistered(id)) continue;

                ctx.createTrigger(id, trigger);
            } catch (IllegalAccessException ignored) { }
        }
    }

    @SuppressWarnings({ "rawtypes" })
    public static void packets(MousePacketContext ctx, MousePacketLoader loader) {
        for (Field f : loader.getClass().getFields()) {
            if (!isRegistrableField(f) || !MousePacketType.class.isAssignableFrom(f.getType())) continue;
            try {
                MousePacketType type = (MousePacketType) f.get(null);
                if (type == null || ctx.isRegistered(type)) continue;

                ResourceLocation id = ctx.id(MouseStrings.toSnakeCase(f.getName()));
                if (ctx.isRegistered(id)) continue;

                ctx.createPacket(id, type);
            } catch (IllegalAccessException ignored) { }
        }
    }

    public static boolean isRegistrableField(Field f) {
        int mod = f.getModifiers();
        return !f.isSynthetic()
                && !f.isAnnotationPresent(SkipAutoLoad.class)
                && Modifier.isPublic(mod)
                && Modifier.isStatic(mod)
                && Modifier.isFinal(mod);
    }
}