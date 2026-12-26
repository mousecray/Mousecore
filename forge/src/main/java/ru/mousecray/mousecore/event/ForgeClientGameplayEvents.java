/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.event;

import net.minecraftforge.client.event.*;
import net.minecraftforge.client.event.sound.PlaySoundEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import ru.mousecray.mousecore.api.arch.event.MouseEventBus;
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
import ru.mousecray.mousecore.api.arch.event.entity.player.MousePlayerTickEvent;

public final class ForgeClientGameplayEvents {
    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (!MouseEventBus.hasListeners(MouseClientTickEvent.class)) return;
        MousePlayerTickEvent.Phase phase = event.phase == TickEvent.Phase.START
                ? MousePlayerTickEvent.Phase.START
                : MousePlayerTickEvent.Phase.END;
        MouseEventBus.post(new MouseClientTickEvent(phase));
    }

    @SubscribeEvent
    public void onKeyInput(InputEvent.Key event) {
        if (MouseEventBus.hasListeners(MouseKeyInputEvent.class)) {
            MouseEventBus.post(new MouseKeyInputEvent(
                    event.getKey(),
                    event.getScanCode(),
                    event.getAction(),
                    event.getModifiers()
            ));
        }
    }

    @SubscribeEvent
    public void onMouseButtonPre(InputEvent.MouseButton.Pre event) {
        if (!MouseEventBus.hasListeners(MouseButtonInputEvent.class)) return;
        MouseButtonInputEvent custom = MouseEventBus.post(new MouseButtonInputEvent(
                MouseButtonInputEvent.Phase.PRE,
                event.getButton(),
                event.getAction(),
                event.getModifiers()
        ));
        if (custom.isCanceled()) event.setCanceled(true);
    }

    @SubscribeEvent
    public void onMouseButtonPost(InputEvent.MouseButton.Post event) {
        if (MouseEventBus.hasListeners(MouseButtonInputEvent.class)) {
            MouseEventBus.post(new MouseButtonInputEvent(
                    MouseButtonInputEvent.Phase.POST,
                    event.getButton(),
                    event.getAction(),
                    event.getModifiers()
            ));
        }
    }

    @SubscribeEvent
    public void onMouseScrolling(InputEvent.MouseScrollingEvent event) {
        if (!MouseEventBus.hasListeners(MouseScrollInputEvent.class)) return;
        MouseScrollInputEvent custom = MouseEventBus.post(new MouseScrollInputEvent(
                event.getScrollDelta(),
                event.isLeftDown(),
                event.isMiddleDown(),
                event.isRightDown(),
                event.getMouseX(),
                event.getMouseY()
        ));
        if (custom.isCanceled()) event.setCanceled(true);
    }

    @SubscribeEvent
    public void onScreenInitPre(ScreenEvent.Init.Pre event) {
        if (!MouseEventBus.hasListeners(MouseScreenInitEvent.class)) return;
        MouseScreenInitEvent custom = MouseEventBus.post(new MouseScreenInitEvent(
                event.getScreen(),
                MouseButtonInputEvent.Phase.PRE,
                event::addListener,
                event::removeListener,
                event.getListenersList()
        ));
        if (custom.isCanceled()) event.setCanceled(true);
    }

    @SubscribeEvent
    public void onScreenInitPost(ScreenEvent.Init.Post event) {
        if (MouseEventBus.hasListeners(MouseScreenInitEvent.class)) {
            MouseEventBus.post(new MouseScreenInitEvent(
                    event.getScreen(),
                    MouseButtonInputEvent.Phase.POST,
                    event::addListener,
                    event::removeListener,
                    event.getListenersList()
            ));
        }
    }

    @SubscribeEvent
    public void onScreenOpening(ScreenEvent.Opening event) {
        if (!MouseEventBus.hasListeners(MouseScreenOpeningEvent.class)) return;
        MouseScreenOpeningEvent custom = MouseEventBus.post(new MouseScreenOpeningEvent(
                event.getCurrentScreen(),
                event.getNewScreen()
        ));
        if (custom.isCanceled()) {
            event.setCanceled(true);
        } else {
            event.setNewScreen(custom.getNewScreen());
        }
    }

    @SubscribeEvent
    public void onScreenClosing(ScreenEvent.Closing event) {
        if (MouseEventBus.hasListeners(MouseScreenClosingEvent.class)) {
            MouseEventBus.post(new MouseScreenClosingEvent(event.getScreen()));
        }
    }

    @SubscribeEvent
    public void onScreenRenderPre(ScreenEvent.Render.Pre event) {
        if (!MouseEventBus.hasListeners(MouseScreenRenderEvent.class)) return;
        MouseScreenRenderEvent custom = MouseEventBus.post(new MouseScreenRenderEvent(
                event.getScreen(),
                MouseButtonInputEvent.Phase.PRE,
                event.getGuiGraphics(),
                event.getMouseX(),
                event.getMouseY(),
                event.getPartialTick()
        ));
        if (custom.isCanceled()) event.setCanceled(true);
    }

    @SubscribeEvent
    public void onScreenRenderPost(ScreenEvent.Render.Post event) {
        if (MouseEventBus.hasListeners(MouseScreenRenderEvent.class)) {
            MouseEventBus.post(new MouseScreenRenderEvent(
                    event.getScreen(),
                    MouseButtonInputEvent.Phase.POST,
                    event.getGuiGraphics(),
                    event.getMouseX(),
                    event.getMouseY(),
                    event.getPartialTick()
            ));
        }
    }

    @SubscribeEvent
    public void onScreenKeyPressedPre(ScreenEvent.KeyPressed.Pre event) {
        if (!MouseEventBus.hasListeners(MouseScreenKeyPressedEvent.class)) return;
        MouseScreenKeyPressedEvent custom = MouseEventBus.post(new MouseScreenKeyPressedEvent(
                event.getScreen(),
                MouseButtonInputEvent.Phase.PRE,
                event.getKeyCode(),
                event.getScanCode(),
                event.getModifiers()
        ));
        if (custom.isCanceled()) event.setCanceled(true);
    }

    @SubscribeEvent
    public void onScreenKeyPressedPost(ScreenEvent.KeyPressed.Post event) {
        if (MouseEventBus.hasListeners(MouseScreenKeyPressedEvent.class)) {
            MouseEventBus.post(new MouseScreenKeyPressedEvent(
                    event.getScreen(),
                    MouseButtonInputEvent.Phase.POST,
                    event.getKeyCode(),
                    event.getScanCode(),
                    event.getModifiers()
            ));
        }
    }

    @SubscribeEvent
    public void onScreenMousePressedPre(ScreenEvent.MouseButtonPressed.Pre event) {
        if (!MouseEventBus.hasListeners(MouseScreenMouseClickedEvent.class)) return;
        MouseScreenMouseClickedEvent custom = MouseEventBus.post(new MouseScreenMouseClickedEvent(
                event.getScreen(),
                MouseButtonInputEvent.Phase.PRE,
                event.getMouseX(),
                event.getMouseY(),
                event.getButton()
        ));
        if (custom.isCanceled()) event.setCanceled(true);
    }

    @SubscribeEvent
    public void onScreenMousePressedPost(ScreenEvent.MouseButtonPressed.Post event) {
        if (MouseEventBus.hasListeners(MouseScreenMouseClickedEvent.class)) {
            MouseEventBus.post(new MouseScreenMouseClickedEvent(
                    event.getScreen(),
                    MouseButtonInputEvent.Phase.POST,
                    event.getMouseX(),
                    event.getMouseY(),
                    event.getButton()
            ));
        }
    }

    @SubscribeEvent
    public void onContainerRenderBg(ContainerScreenEvent.Render.Background event) {
        if (MouseEventBus.hasListeners(MouseContainerScreenRenderBgEvent.class)) {
            MouseEventBus.post(new MouseContainerScreenRenderBgEvent(
                    event.getContainerScreen(),
                    event.getGuiGraphics(),
                    event.getMouseX(),
                    event.getMouseY()
            ));
        }
    }

    @SubscribeEvent
    public void onContainerRenderFg(ContainerScreenEvent.Render.Foreground event) {
        if (MouseEventBus.hasListeners(MouseContainerScreenRenderFgEvent.class)) {
            MouseEventBus.post(new MouseContainerScreenRenderFgEvent(
                    event.getContainerScreen(),
                    event.getGuiGraphics(),
                    event.getMouseX(),
                    event.getMouseY()
            ));
        }
    }

    @SubscribeEvent
    public void onRenderGuiPre(RenderGuiEvent.Pre event) {
        if (!MouseEventBus.hasListeners(MouseRenderGuiEvent.class)) return;
        MouseRenderGuiEvent custom = MouseEventBus.post(new MouseRenderGuiEvent(
                MouseButtonInputEvent.Phase.PRE,
                event.getGuiGraphics(),
                event.getPartialTick()
        ));
        if (custom.isCanceled()) event.setCanceled(true);
    }

    @SubscribeEvent
    public void onRenderGuiPost(RenderGuiEvent.Post event) {
        if (MouseEventBus.hasListeners(MouseRenderGuiEvent.class)) {
            MouseEventBus.post(new MouseRenderGuiEvent(
                    MouseButtonInputEvent.Phase.POST,
                    event.getGuiGraphics(),
                    event.getPartialTick()
            ));
        }
    }

    @SubscribeEvent
    public void onItemTooltip(ItemTooltipEvent event) {
        if (MouseEventBus.hasListeners(MouseItemTooltipEvent.class)) {
            MouseEventBus.post(new MouseItemTooltipEvent(
                    event.getItemStack(),
                    event.getEntity(),
                    event.getToolTip(),
                    event.getFlags()
            ));
        }
    }

    @SubscribeEvent
    public void onRenderTooltipPre(RenderTooltipEvent.Pre event) {
        if (!MouseEventBus.hasListeners(MouseRenderTooltipEvent.class)) return;
        MouseRenderTooltipEvent custom = MouseEventBus.post(new MouseRenderTooltipEvent(
                event.getItemStack(),
                event.getGraphics(),
                event.getX(),
                event.getY(),
                event.getFont()
        ));
        if (custom.isCanceled()) {
            event.setCanceled(true);
        } else {
            event.setX(custom.getX());
            event.setY(custom.getY());
        }
    }

    @SubscribeEvent
    public void onComputeFov(ViewportEvent.ComputeFov event) {
        if (!MouseEventBus.hasListeners(MouseViewportComputeFovEvent.class)) return;
        MouseViewportComputeFovEvent custom = MouseEventBus.post(new MouseViewportComputeFovEvent(
                event.getCamera(),
                event.getPartialTick(),
                event.getFOV()
        ));
        event.setFOV(custom.getFov());
    }

    @SubscribeEvent
    public void onComputeCameraAngles(ViewportEvent.ComputeCameraAngles event) {
        if (!MouseEventBus.hasListeners(MouseViewportComputeCameraAnglesEvent.class)) return;
        MouseViewportComputeCameraAnglesEvent custom = MouseEventBus.post(new MouseViewportComputeCameraAnglesEvent(
                event.getCamera(),
                event.getPartialTick(),
                event.getYaw(),
                event.getPitch(),
                event.getRoll()
        ));
        event.setYaw(custom.getYaw());
        event.setPitch(custom.getPitch());
        event.setRoll(custom.getRoll());
    }

    @SubscribeEvent
    public void onClientChat(ClientChatEvent event) {
        if (!MouseEventBus.hasListeners(MouseClientChatEvent.class)) return;
        MouseClientChatEvent custom = MouseEventBus.post(new MouseClientChatEvent(event.getMessage()));
        if (custom.isCanceled()) {
            event.setCanceled(true);
        } else {
            event.setMessage(custom.getMessage());
        }
    }

    @SubscribeEvent
    public void onClientChatReceived(ClientChatReceivedEvent event) {
        if (!MouseEventBus.hasListeners(MouseClientChatReceivedEvent.class)) return;
        MouseClientChatReceivedEvent custom = MouseEventBus.post(new MouseClientChatReceivedEvent(
                event.getMessage(),
                event.getSender(),
                event.isSystem()
        ));
        if (custom.isCanceled()) {
            event.setCanceled(true);
        } else {
            event.setMessage(custom.getMessage());
        }
    }

    @SubscribeEvent
    public void onPlaySound(PlaySoundEvent event) {
        if (!MouseEventBus.hasListeners(MousePlaySoundEvent.class) || event.getOriginalSound() == null) return;
        MousePlaySoundEvent custom = MouseEventBus.post(new MousePlaySoundEvent(
                event.getEngine(),
                event.getName(),
                event.getOriginalSound()
        ));
        event.setSound(custom.getSound());
    }

    @SubscribeEvent
    public void onClientLoggingIn(ClientPlayerNetworkEvent.LoggingIn event) {
        if (MouseEventBus.hasListeners(MouseClientPlayerLoggedInEvent.class)) {
            MouseEventBus.post(new MouseClientPlayerLoggedInEvent(
                    event.getPlayer(),
                    event.getMultiPlayerGameMode(),
                    event.getConnection()
            ));
        }
    }

    @SubscribeEvent
    public void onClientLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        if (MouseEventBus.hasListeners(MouseClientPlayerLoggedOutEvent.class)) {
            MouseEventBus.post(new MouseClientPlayerLoggedOutEvent(
                    event.getPlayer(),
                    event.getMultiPlayerGameMode(),
                    event.getConnection()
            ));
        }
    }
}