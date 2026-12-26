/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.arch.ctx.common;

import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.resources.ResourceLocation;
import ru.mousecray.mousecore.api.arch.content.MouseTrigger;
import ru.mousecray.mousecore.api.arch.ctx.common.MouseTriggerContext;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

public final class ForgeTriggerContext implements MouseTriggerContext {
    private final String                                 modId;
    private final Map<ResourceLocation, MouseTrigger<?>> registered = new ConcurrentHashMap<>();

    public ForgeTriggerContext(String modId) {
        this.modId = modId;
    }

    @Override
    public ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(modId, path);
    }

    @Override
    public <T extends MouseTrigger<?>> T createTrigger(ResourceLocation id, Supplier<T> supplier) {
        T trigger = supplier.get();
        trigger.bind(id);
        registered.put(id, trigger);
        CriteriaTriggers.register(trigger);
        return trigger;
    }

    @Override
    public boolean isRegistered(ResourceLocation id) {
        return registered.containsKey(id);
    }

    @Override
    public boolean isRegistered(MouseTrigger<?> instance) {
        return registered.containsValue(instance);
    }
}