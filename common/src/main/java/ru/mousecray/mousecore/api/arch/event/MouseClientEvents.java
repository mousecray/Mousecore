/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.event;

import ru.mousecray.mousecore.api.arch.event.client.MouseClientTickEvent;
import ru.mousecray.mousecore.api.arch.event.client.chat.MouseClientChatEvent;
import ru.mousecray.mousecore.api.arch.event.client.chat.MouseClientChatReceivedEvent;
import ru.mousecray.mousecore.api.arch.event.client.input.MouseButtonInputEvent;
import ru.mousecray.mousecore.api.arch.event.client.input.MouseKeyInputEvent;
import ru.mousecray.mousecore.api.arch.event.client.input.MouseScrollInputEvent;
import ru.mousecray.mousecore.api.arch.event.client.network.MouseClientPlayerLoggedInEvent;
import ru.mousecray.mousecore.api.arch.event.client.network.MouseClientPlayerLoggedOutEvent;
import ru.mousecray.mousecore.api.arch.event.client.render.*;
import ru.mousecray.mousecore.api.arch.event.client.screen.*;
import ru.mousecray.mousecore.api.arch.event.client.sound.MousePlaySoundEvent;

public interface MouseClientEvents extends MouseEventListener {
    default void onClientTick(MouseClientTickEvent event)                                   { }

    default void onKeyInput(MouseKeyInputEvent event)                                       { }
    default void onMouseButtonInput(MouseButtonInputEvent event)                            { }
    default void onMouseScrollInput(MouseScrollInputEvent event)                            { }

    default void onScreenInit(MouseScreenInitEvent event)                                   { }
    default void onScreenOpening(MouseScreenOpeningEvent event)                             { }
    default void onScreenClosing(MouseScreenClosingEvent event)                             { }
    default void onScreenRender(MouseScreenRenderEvent event)                               { }
    default void onScreenKeyPressed(MouseScreenKeyPressedEvent event)                       { }
    default void onScreenMouseClicked(MouseScreenMouseClickedEvent event)                   { }
    default void onContainerScreenRenderBg(MouseContainerScreenRenderBgEvent event)         { }
    default void onContainerScreenRenderFg(MouseContainerScreenRenderFgEvent event)         { }

    default void onRenderGui(MouseRenderGuiEvent event)                                     { }
    default void onItemTooltip(MouseItemTooltipEvent event)                                 { }
    default void onRenderTooltip(MouseRenderTooltipEvent event)                             { }
    default void onViewportComputeFov(MouseViewportComputeFovEvent event)                   { }
    default void onViewportComputeCameraAngles(MouseViewportComputeCameraAnglesEvent event) { }

    default void onClientChat(MouseClientChatEvent event)                                   { }
    default void onClientChatReceived(MouseClientChatReceivedEvent event)                   { }
    default void onPlaySound(MousePlaySoundEvent event)                                     { }

    default void onClientPlayerLoggedIn(MouseClientPlayerLoggedInEvent event)               { }
    default void onClientPlayerLoggedOut(MouseClientPlayerLoggedOutEvent event)             { }
}