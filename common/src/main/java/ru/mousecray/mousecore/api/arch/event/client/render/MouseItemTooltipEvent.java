/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.event.client.render;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import ru.mousecray.mousecore.api.arch.event.MouseEvent;
import ru.mousecray.mousecore.api.utils.MouseSide;

import javax.annotation.Nullable;
import java.util.List;

public class MouseItemTooltipEvent extends MouseEvent {
    private final           ItemStack       itemStack;
    @Nullable private final Player          player;
    private final           List<Component> toolTip;
    private final           TooltipFlag     flags;

    public MouseItemTooltipEvent(ItemStack itemStack, @Nullable Player player, List<Component> toolTip, TooltipFlag flags) {
        this.itemStack = itemStack;
        this.player = player;
        this.toolTip = toolTip;
        this.flags = flags;
    }

    @Override public MouseSide getSide() { return MouseSide.CLIENT; }

    public ItemStack getItemStack()      { return itemStack; }
    @Nullable public Player getPlayer()  { return player; }
    public List<Component> getToolTip()  { return toolTip; }
    public TooltipFlag getFlags()        { return flags; }
}