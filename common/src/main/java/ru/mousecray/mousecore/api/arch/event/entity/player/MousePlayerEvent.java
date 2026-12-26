/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.event.entity.player;

import net.minecraft.world.entity.player.Player;
import ru.mousecray.mousecore.api.arch.event.entity.living.MouseLivingEvent;

public abstract class MousePlayerEvent extends MouseLivingEvent {
    protected MousePlayerEvent(Player entity) { super(entity); }

    @Override public Player getEntity()       { return (Player) super.getEntity(); }
}