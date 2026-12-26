/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.event.entity;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import ru.mousecray.mousecore.api.arch.event.entity.living.MouseLivingEvent;

import javax.annotation.Nullable;

public class MouseLivingExperienceDropEvent extends MouseLivingEvent {
    @Nullable private final Player attackingPlayer;
    private                 int    droppedExperience;

    public MouseLivingExperienceDropEvent(LivingEntity entity, @Nullable Player attackingPlayer, int droppedExperience) {
        super(entity);
        this.attackingPlayer = attackingPlayer;
        this.droppedExperience = droppedExperience;
    }

    @Override public boolean isCancelable()                 { return true; }

    @Nullable public Player getAttackingPlayer()            { return attackingPlayer; }
    public int getDroppedExperience()                       { return droppedExperience; }
    public void setDroppedExperience(int droppedExperience) { this.droppedExperience = droppedExperience; }
}