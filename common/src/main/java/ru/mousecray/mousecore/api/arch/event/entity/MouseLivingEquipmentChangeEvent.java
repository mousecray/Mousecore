/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.event.entity;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import ru.mousecray.mousecore.api.arch.event.entity.living.MouseLivingEvent;

public class MouseLivingEquipmentChangeEvent extends MouseLivingEvent {
    private final EquipmentSlot slot;
    private final ItemStack     from;
    private final ItemStack     to;

    public MouseLivingEquipmentChangeEvent(LivingEntity entity, EquipmentSlot slot, ItemStack from, ItemStack to) {
        super(entity);
        this.slot = slot;
        this.from = from;
        this.to = to;
    }

    public EquipmentSlot getSlot() { return slot; }
    public ItemStack getFrom()     { return from; }
    public ItemStack getTo()       { return to; }
}