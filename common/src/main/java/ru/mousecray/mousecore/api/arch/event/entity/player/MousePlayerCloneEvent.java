/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.event.entity.player;

import net.minecraft.world.entity.player.Player;

public class MousePlayerCloneEvent extends MousePlayerEvent {
    private final Player  original;
    private final boolean wasDeath;

    public MousePlayerCloneEvent(Player original, Player newPlayer, boolean wasDeath) {
        super(newPlayer);
        this.original = original;
        this.wasDeath = wasDeath;
    }

    public Player getOriginal() { return original; }

    public boolean isWasDeath() { return wasDeath; }
}