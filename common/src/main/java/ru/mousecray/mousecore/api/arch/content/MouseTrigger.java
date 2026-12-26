/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.content;

import com.google.gson.JsonObject;
import net.minecraft.advancements.critereon.AbstractCriterionTriggerInstance;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.DeserializationContext;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import java.util.function.Predicate;

@ParametersAreNonnullByDefault
public abstract class MouseTrigger<T extends AbstractCriterionTriggerInstance> extends SimpleCriterionTrigger<T> {
    @Nullable
    private ResourceLocation id;

    public void bind(ResourceLocation id) {
        if (this.id != null && !this.id.equals(id)) {
            throw new IllegalStateException("Trigger already bound to '" + this.id + "', cannot rebind to '" + id + "'");
        }
        this.id = id;
    }

    @Override
    public ResourceLocation getId() {
        if (id == null) throw new IllegalStateException("Trigger is not registered: " + getClass().getName());
        return id;
    }

    public boolean isBound() {
        return id != null;
    }

    @Override
    protected abstract T createInstance(JsonObject json, ContextAwarePredicate player, DeserializationContext context);

    protected void fire(ServerPlayer player, Predicate<T> test) {
        trigger(player, test);
    }
}