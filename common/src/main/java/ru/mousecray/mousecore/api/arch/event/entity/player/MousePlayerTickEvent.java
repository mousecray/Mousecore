/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.event.entity.player;

import net.minecraft.world.entity.player.Player;

public class MousePlayerTickEvent extends MousePlayerEvent {
    private final Phase phase;

    public MousePlayerTickEvent(Player player, Phase phase) {
        super(player);
        this.phase = phase;
    }

    public Phase getPhase() { return phase; }

    public enum Phase {
        START,
        END
    }
}