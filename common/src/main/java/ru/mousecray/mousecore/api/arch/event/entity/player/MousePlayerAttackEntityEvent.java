/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.event.entity.player;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

public class MousePlayerAttackEntityEvent extends MousePlayerEvent {
    private final Entity target;

    public MousePlayerAttackEntityEvent(Player player, Entity target) {
        super(player);
        this.target = target;
    }

    @Override public boolean isCancelable() { return true; }

    public Entity getTarget()               { return target; }
}