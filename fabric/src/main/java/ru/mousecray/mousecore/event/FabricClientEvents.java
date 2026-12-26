/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.event;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import ru.mousecray.mousecore.api.arch.event.MouseEventBus;
import ru.mousecray.mousecore.api.arch.event.client.MouseClientTickEvent;
import ru.mousecray.mousecore.api.arch.event.client.chat.MouseClientChatEvent;
import ru.mousecray.mousecore.api.arch.event.client.chat.MouseClientChatReceivedEvent;
import ru.mousecray.mousecore.api.arch.event.client.input.MouseButtonInputEvent;
import ru.mousecray.mousecore.api.arch.event.client.network.MouseClientPlayerLoggedInEvent;
import ru.mousecray.mousecore.api.arch.event.client.network.MouseClientPlayerLoggedOutEvent;
import ru.mousecray.mousecore.api.arch.event.client.render.MouseItemTooltipEvent;
import ru.mousecray.mousecore.api.arch.event.client.screen.*;
import ru.mousecray.mousecore.api.arch.event.entity.player.MousePlayerTickEvent;

import java.util.List;

public final class FabricClientEvents {
    private static final ThreadLocal<String> PENDING_MODIFIED_CHAT = new ThreadLocal<>();

    private FabricClientEvents() { }

    public static void registerAll() {
        ClientTickEvents.START_CLIENT_TICK.register(client -> {
            if (MouseEventBus.hasListeners(MouseClientTickEvent.class)) {
                MouseEventBus.post(new MouseClientTickEvent(MousePlayerTickEvent.Phase.START));
            }
        });
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (MouseEventBus.hasListeners(MouseClientTickEvent.class)) {
                MouseEventBus.post(new MouseClientTickEvent(MousePlayerTickEvent.Phase.END));
            }
        });

        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
            if (MouseEventBus.hasListeners(MouseClientPlayerLoggedInEvent.class) && client.player != null && client.gameMode != null) {
                MouseEventBus.post(new MouseClientPlayerLoggedInEvent(client.player, client.gameMode, handler.getConnection()));
            }
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            if (MouseEventBus.hasListeners(MouseClientPlayerLoggedOutEvent.class)) {
                MouseEventBus.post(new MouseClientPlayerLoggedOutEvent(client.player, client.gameMode, handler.getConnection()));
            }
        });

        ItemTooltipCallback.EVENT.register((stack, context, lines) -> {
            if (MouseEventBus.hasListeners(MouseItemTooltipEvent.class)) {
                MouseEventBus.post(new MouseItemTooltipEvent(stack, Minecraft.getInstance().player, lines, context));
            }
        });

        ClientSendMessageEvents.ALLOW_CHAT.register(message -> {
            PENDING_MODIFIED_CHAT.remove();
            if (!MouseEventBus.hasListeners(MouseClientChatEvent.class)) return true;
            MouseClientChatEvent custom = MouseEventBus.post(new MouseClientChatEvent(message));
            if (custom.isCanceled()) return false;
            if (!custom.getMessage().equals(message)) {
                PENDING_MODIFIED_CHAT.set(custom.getMessage());
            }
            return true;
        });
        ClientSendMessageEvents.MODIFY_CHAT.register(message -> {
            String modified = PENDING_MODIFIED_CHAT.get();
            PENDING_MODIFIED_CHAT.remove();
            return modified != null ? modified : message;
        });

        ClientReceiveMessageEvents.ALLOW_CHAT.register((message, signedMessage, sender, params, timestamp) -> {
            if (!MouseEventBus.hasListeners(MouseClientChatReceivedEvent.class)) return true;
            return !MouseEventBus.post(new MouseClientChatReceivedEvent(
                    message,
                    sender != null ? sender.getId() : null,
                    false
            )).isCanceled();
        });
        ClientReceiveMessageEvents.ALLOW_GAME.register((message, overlay) -> {
            if (!MouseEventBus.hasListeners(MouseClientChatReceivedEvent.class)) return true;
            return !MouseEventBus.post(new MouseClientChatReceivedEvent(message, null, true)).isCanceled();
        });

        ScreenEvents.BEFORE_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (MouseEventBus.hasListeners(MouseScreenInitEvent.class)) {
                List<AbstractWidget> buttons = Screens.getButtons(screen);
                MouseEventBus.post(new MouseScreenInitEvent(
                        screen,
                        MouseButtonInputEvent.Phase.PRE,
                        w -> { if (w instanceof AbstractWidget widget) buttons.add(widget); },
                        w -> { if (w instanceof AbstractWidget widget) buttons.remove(widget); },
                        screen.children()
                ));
            }
        });

        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (MouseEventBus.hasListeners(MouseScreenInitEvent.class)) {
                List<AbstractWidget> buttons = Screens.getButtons(screen);
                MouseEventBus.post(new MouseScreenInitEvent(
                        screen,
                        MouseButtonInputEvent.Phase.POST,
                        w -> { if (w instanceof AbstractWidget widget) buttons.add(widget); },
                        w -> { if (w instanceof AbstractWidget widget) buttons.remove(widget); },
                        screen.children()
                ));
            }

            if (MouseEventBus.hasListeners(MouseScreenRenderEvent.class)) {
                ScreenEvents.beforeRender(screen).register((s, drawContext, mouseX, mouseY, tickDelta) ->
                        MouseEventBus.post(new MouseScreenRenderEvent(s, MouseButtonInputEvent.Phase.PRE, drawContext, mouseX, mouseY, tickDelta))
                );
                ScreenEvents.afterRender(screen).register((s, drawContext, mouseX, mouseY, tickDelta) ->
                        MouseEventBus.post(new MouseScreenRenderEvent(s, MouseButtonInputEvent.Phase.POST, drawContext, mouseX, mouseY, tickDelta))
                );
            }

            if (MouseEventBus.hasListeners(MouseScreenClosingEvent.class)) {
                ScreenEvents.remove(screen).register(s -> MouseEventBus.post(new MouseScreenClosingEvent(s)));
            }

            if (MouseEventBus.hasListeners(MouseScreenKeyPressedEvent.class)) {
                ScreenKeyboardEvents.allowKeyPress(screen).register((s, key, scancode, modifiers) ->
                        !MouseEventBus.post(new MouseScreenKeyPressedEvent(s, MouseButtonInputEvent.Phase.PRE, key, scancode, modifiers)).isCanceled()
                );
                ScreenKeyboardEvents.afterKeyPress(screen).register((s, key, scancode, modifiers) ->
                        MouseEventBus.post(new MouseScreenKeyPressedEvent(s, MouseButtonInputEvent.Phase.POST, key, scancode, modifiers))
                );
            }

            if (MouseEventBus.hasListeners(MouseScreenMouseClickedEvent.class)) {
                ScreenMouseEvents.allowMouseClick(screen).register((s, mouseX, mouseY, button) ->
                        !MouseEventBus.post(new MouseScreenMouseClickedEvent(s, MouseButtonInputEvent.Phase.PRE, mouseX, mouseY, button)).isCanceled()
                );
                ScreenMouseEvents.afterMouseClick(screen).register((s, mouseX, mouseY, button) ->
                        MouseEventBus.post(new MouseScreenMouseClickedEvent(s, MouseButtonInputEvent.Phase.POST, mouseX, mouseY, button))
                );
            }
        });
    }
}