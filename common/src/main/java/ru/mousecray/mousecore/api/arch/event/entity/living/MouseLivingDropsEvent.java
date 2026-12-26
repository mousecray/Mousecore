/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.event.entity.living;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;

import java.util.Collection;

public class MouseLivingDropsEvent extends MouseLivingEvent {
    private final DamageSource           source;
    private final Collection<ItemEntity> drops;
    private final int                    lootingLevel;
    private final boolean                recentlyHit;

    public MouseLivingDropsEvent(LivingEntity entity, DamageSource source, Collection<ItemEntity> drops, int lootingLevel, boolean recentlyHit) {
        super(entity);
        this.source = source;
        this.drops = drops;
        this.lootingLevel = lootingLevel;
        this.recentlyHit = recentlyHit;
    }

    @Override public boolean isCancelable()  { return true; }

    public DamageSource getSource()          { return source; }
    public Collection<ItemEntity> getDrops() { return drops; }
    public int getLootingLevel()             { return lootingLevel; }
    public boolean isRecentlyHit()           { return recentlyHit; }
}