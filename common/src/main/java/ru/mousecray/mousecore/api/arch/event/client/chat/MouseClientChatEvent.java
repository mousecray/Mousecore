/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.event.client.chat;

import ru.mousecray.mousecore.api.arch.event.MouseEvent;
import ru.mousecray.mousecore.api.utils.MouseSide;

public class MouseClientChatEvent extends MouseEvent {
    private final String originalMessage;
    private       String message;

    public MouseClientChatEvent(String message) {
        originalMessage = message;
        this.message = message;
    }

    @Override public MouseSide getSide()    { return MouseSide.CLIENT; }

    @Override public boolean isCancelable() { return true; }

    public String getOriginalMessage()      { return originalMessage; }
    public String getMessage()              { return message; }
    public void setMessage(String message)  { this.message = message; }
}