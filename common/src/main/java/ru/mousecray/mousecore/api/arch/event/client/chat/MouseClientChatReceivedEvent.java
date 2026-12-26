/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.event.client.chat;

import net.minecraft.network.chat.Component;
import ru.mousecray.mousecore.api.arch.event.MouseEvent;
import ru.mousecray.mousecore.api.utils.MouseSide;

import javax.annotation.Nullable;
import java.util.UUID;

public class MouseClientChatReceivedEvent extends MouseEvent {
    private                 Component message;
    @Nullable private final UUID      sender;
    private final           boolean   system;

    public MouseClientChatReceivedEvent(Component message, @Nullable UUID sender, boolean system) {
        this.message = message;
        this.sender = sender;
        this.system = system;
    }

    @Override public MouseSide getSide()      { return MouseSide.CLIENT; }

    @Override public boolean isCancelable()   { return true; }

    public Component getMessage()             { return message; }
    public void setMessage(Component message) { this.message = message; }
    @Nullable public UUID getSender()         { return sender; }
    public boolean isSystem()                 { return system; }
}