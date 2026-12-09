/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.core.client.gui.event;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.sounds.SoundEvent;
import ru.mousecray.mousecore.core.client.gui.MGuiElement;
import ru.mousecray.mousecore.core.client.gui.component.sound.MSoundSourceType;
import ru.mousecray.mousecore.core.client.gui.misc.MoveDirection;
import ru.mousecray.mousecore.core.client.gui.misc.ScrollDirection;

import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
public class GuiEventFactory {
    public static <T extends MGuiElement<T>> void pushMouseClickEvent(GuiMouseClickEvent<T> event, int x, int y) {
        event.reset();
        event.setMouseX(x);
        event.setMouseY(y);
    }

    public static <T extends MGuiElement<T>> void pushMouseMoveEvent(GuiMouseMoveEvent<T> event, int x, int y, @Nullable MoveDirection moveDirection) {
        event.reset();
        event.setMouseX(x);
        event.setMouseY(y);
        event.setMoveDirection(moveDirection);
    }

    public static <T extends MGuiElement<T>> void pushMouseScrollEvent(GuiMouseScrollEvent<T> event, int x, int y, @Nullable ScrollDirection scrollDirection, int scrollAmount) {
        event.reset();
        event.setMouseX(x);
        event.setMouseY(y);
        event.setScrollDirection(scrollDirection);
        event.setScrollAmount(Math.abs(scrollAmount));
    }

    public static <T extends MGuiElement<T>> void pushMouseDragEvent(GuiMouseDragEvent<T> event, int x, int y, @Nullable MoveDirection moveDirection, int diffX, int diffY, int tickDown) {
        event.reset();
        event.setMouseX(x);
        event.setMouseY(y);
        event.setMoveDirection(moveDirection);
        event.setDiffX(diffX);
        event.setDiffY(diffY);
        event.setTickDown(tickDown);
    }

    public static <T extends MGuiElement<T>> void pushTickEvent(GuiTickEvent<T> event, int x, int y, float partialTick) {
        event.reset();
        event.setMouseX(x);
        event.setMouseY(y);
        event.setPartialTick(partialTick);
    }

    public static <T extends MGuiElement<T>> void pushTickEvent(GuiTickEvent<T> event, GuiGraphics guiGraphics, int x, int y, float partialTick) {
        event.reset();
        event.setGuiGraphics(guiGraphics);
        event.setMouseX(x);
        event.setMouseY(y);
        event.setPartialTick(partialTick);
    }

    public static <T extends MGuiElement<T>> void pushTextTypedEvent(GuiTextTypedEvent<T> event, int x, int y, int cursorPos, int selectionEnd, @Nullable String oldText, @Nullable String newText) {
        event.reset();
        event.setMouseX(x);
        event.setMouseY(y);
        event.setCursorPos(cursorPos);
        event.setSelectionEnd(selectionEnd);
        event.setOldText(oldText);
        event.setNewText(newText);
    }

    public static <T extends MGuiElement<T>> void pushKeyEvent(GuiKeyEvent<T> event, int x, int y, char typedChar, int keyCode) {
        pushKeyEvent(event, x, y, typedChar, keyCode, 0, 0);
    }

    public static <T extends MGuiElement<T>> void pushKeyEvent(GuiKeyEvent<T> event, int x, int y, char typedChar, int keyCode, int scanCode, int modifiers) {
        event.reset();
        event.setMouseX(x);
        event.setMouseY(y);
        event.setTypedChar(typedChar);
        event.setKeyCode(keyCode);
        event.setScanCode(scanCode);
        event.setModifiers(modifiers);
    }

    public static <T extends MGuiElement<T>> void pushSoundEvent(GuiSoundEvent<T> event, int x, int y, SoundManager handler, SoundEvent sound, MSoundSourceType source) {
        event.reset();
        event.setMouseX(x);
        event.setMouseY(y);
        event.setSound(sound);
        event.setSource(source);
        event.setHandler(handler);
    }

    public static <T extends MGuiElement<T>> void pushSliderChangedEvent(GuiSliderChangedEvent<T> event, int x, int y, int oldValue, int newValue) {
        event.reset();
        event.setMouseX(x);
        event.setMouseY(y);
        event.setOldValue(oldValue);
        event.setNewValue(newValue);
    }
}