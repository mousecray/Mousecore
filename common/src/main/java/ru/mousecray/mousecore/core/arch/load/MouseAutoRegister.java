/*******************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 ******************************************************************************/

package ru.mousecray.mousecore.core.arch.load;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import ru.mousecray.mousecore.api.arch.ctx.common.MouseBlockContext;
import ru.mousecray.mousecore.api.arch.ctx.common.MouseEntityContext;
import ru.mousecray.mousecore.api.arch.ctx.common.MouseItemContext;
import ru.mousecray.mousecore.api.arch.loader.common.MouseBlockLoader;
import ru.mousecray.mousecore.api.arch.loader.common.MouseEntityLoader;
import ru.mousecray.mousecore.api.arch.loader.common.MouseItemLoader;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Locale;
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

                ResourceLocation id = ctx.id(toSnakeCase(f.getName()));
                if (ctx.isRegistered(id)) continue;

                ctx.createBlockAndItem(id, () -> block);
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

                ResourceLocation id = ctx.id(toSnakeCase(f.getName()));
                if (ctx.isRegistered(id)) continue;

                ctx.createItem(id, () -> item);
            } catch (IllegalAccessException ignored) { }
        }
    }

    @SuppressWarnings({ "rawtypes" })
    public static void entities(MouseEntityContext ctx, MouseEntityLoader loader) {
        for (Field f : loader.getClass().getFields()) {
            if (!isRegistrableField(f)) continue;
            if (!EntityType.class.isAssignableFrom(f.getType())) continue;
            try {
                EntityType<?> type = (EntityType<?>) f.get(null);
                if (type == null || ctx.isRegistered(type)) continue;

                ResourceLocation id = ctx.id(toSnakeCase(f.getName()));
                if (ctx.isRegistered(id)) continue;

                ctx.createEntityType(id, (Supplier) () -> type);
            } catch (IllegalAccessException ignored) { }
        }
    }

    private static boolean isRegistrableField(Field f) {
        int mod = f.getModifiers();
        return !f.isSynthetic()
                && Modifier.isPublic(mod)
                && Modifier.isStatic(mod)
                && Modifier.isFinal(mod);
    }

    private static String toSnakeCase(String name) {
        if (name == null || name.isEmpty()) return "";
        return name.replaceAll("([a-z0-9])([A-Z])", "$1_$2")
                .replace("__", "_")
                .toLowerCase(Locale.ROOT);
    }
}