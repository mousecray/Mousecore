/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.ctx.common;

import net.minecraft.resources.ResourceLocation;
import ru.mousecray.mousecore.api.arch.content.MouseTrigger;

import java.util.function.Supplier;

public interface MouseTriggerContext {
    ResourceLocation id(String path);

    <T extends MouseTrigger<?>> T createTrigger(ResourceLocation id, Supplier<T> supplier);

    default <T extends MouseTrigger<?>> T createTrigger(ResourceLocation id, T instance) {
        return createTrigger(id, (Supplier<T>) () -> instance);
    }

    boolean isRegistered(ResourceLocation id);
    boolean isRegistered(MouseTrigger<?> instance);
}