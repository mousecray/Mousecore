/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.core.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;
import ru.mousecray.mousecore.api.anno.MethodReturnsNonnullByDefault;
import ru.mousecray.mousecore.api.log.ConsoleColor;
import ru.mousecray.mousecore.api.log.LogPrefixes;
import ru.mousecray.mousecore.api.platform.GuiPlatformBridge;
import ru.mousecray.mousecore.core.client.gui.component.color.MGuiColorPack;
import ru.mousecray.mousecore.core.client.gui.component.lang.MGuiString;
import ru.mousecray.mousecore.core.client.gui.component.sound.MGuiSoundPack;
import ru.mousecray.mousecore.core.client.gui.component.state.MGuiElementState;
import ru.mousecray.mousecore.core.client.gui.dim.GuiShape;
import ru.mousecray.mousecore.core.client.gui.dim.IGuiShape;
import ru.mousecray.mousecore.core.client.gui.event.GuiKeyEvent;
import ru.mousecray.mousecore.core.client.gui.event.GuiMouseClickEvent;
import ru.mousecray.mousecore.core.client.gui.event.GuiMouseMoveEvent;
import ru.mousecray.mousecore.core.client.gui.misc.MoveDirection;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodReturnsNonnullByDefault
public abstract class MGuiButton<T extends MGuiButton<T>> extends AbstractButton implements MGuiElement<T> {
    protected final MGuiElementCore<T> core;
    private         int                id;

    public MGuiButton(GuiShape shape) {
        super((int) shape.x(), (int) shape.y(), (int) shape.width(), (int) shape.height(), Component.empty());

        core = new MGuiElementCore<>(shape);
        core.bindEvents(Minecraft.getInstance(), self());

        setColorPack(MGuiColorPack.CONTROL_SIMPLE());
        setSoundPack(MGuiSoundPack.CONTROL_SIMPLE());

        getStateManager().setChangeListener(() -> {
            active = !getStateManager().has(MGuiElementState.DISABLED);
            visible = !getStateManager().has(MGuiElementState.HIDDEN);
            isHovered = getStateManager().has(MGuiElementState.HOVERED);
            focused = getStateManager().has(MGuiElementState.FOCUSED);
        });
    }

    @SuppressWarnings("unchecked") @Override public T self() { return (T) this; }
    @Override public MGuiElementCore<T> getCore()            { return core; }
    @Override public void setId(int id)                      { this.id = id; }
    @Override public int getId()                             { return id; }

    @Override
    public void setGuiString(MGuiString guiString) {
        MGuiElement.super.setGuiString(guiString);
        setMessage(Component.literal(guiString.get()));
    }

    @Override
    public void setupShapeToVanilla(IGuiShape result) {
        x = (int) result.x();
        y = (int) result.y();
        width = (int) result.width();
        height = (int) result.height();
    }

    @Override
    public void onKeyPressed(GuiKeyEvent<T> event) {
        if (!event.isCancelled() && (event.getKeyCode() == GLFW.GLFW_KEY_ENTER || event.getKeyCode() == GLFW.GLFW_KEY_KP_ENTER)) {
            dispatchMousePressed(event.getMc(), x + width / 2, y + height / 2, 0);
            dispatchMouseReleased(event.getMc(), x + width / 2, y + height / 2, 0);
            event.consume();
        }
    }

    @Override public abstract void onClick(GuiMouseClickEvent<T> event);

    @Override
    public void onPress() {
        performClickFromVanilla();
    }

    @Override
    public boolean mouseHover(Minecraft mc, int mouseX, int mouseY) {
        return MGuiElement.super.mouseHover(mc, mouseX, mouseY);
    }

    @Override
    public boolean mousePressed(Minecraft mc, int mouseX, int mouseY) {
        return MGuiElement.super.mousePressed(mc, mouseX, mouseY);
    }

    @Override public final int getHoverState(boolean mouseOver)           { return MGuiElement.super.getHoverState(mouseOver); }
    @Override public void mouseReleased(int mouseX, int mouseY)           { MGuiElement.super.mouseReleased(mouseX, mouseY); }
    @Override public final void playPressSound(SoundManager soundHandler) { MGuiElement.super.playPressSound(soundHandler); }
    @Override public boolean isMouseOver()                                { return MGuiElement.super.isMouseOver(); }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (isValidClickButton(button)) {
            return dispatchMousePressed(Minecraft.getInstance(), (int) mouseX, (int) mouseY, button);
        }
        return false;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (isValidClickButton(button)) {
            dispatchMouseReleased(Minecraft.getInstance(), (int) mouseX, (int) mouseY, button);
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (isValidClickButton(button) && getCore().getTickDown() >= 0) {
            int                  mx        = (int) mouseX;
            int                  my        = (int) mouseY;
            GuiMouseMoveEvent<T> moveEvent = getCore().getMoveEvent();
            int                  diffX     = mx - moveEvent.getMouseX();
            int                  diffY     = my - moveEvent.getMouseY();
            MoveDirection        direction = MoveDirection.getMoveDirection(diffX, diffY);
            if (direction != null) return dispatchMouseDragged(Minecraft.getInstance(), mx, my, direction, diffX, diffY);
        }
        return false;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        GuiMouseMoveEvent<T> moveEvent = getCore().getMoveEvent();
        return dispatchKeyPressed(Minecraft.getInstance(), moveEvent.getMouseX(), moveEvent.getMouseY(), keyCode, scanCode, modifiers);
    }

    @Override
    public boolean charTyped(char codePoint, int modifiers) {
        GuiMouseMoveEvent<T> moveEvent = getCore().getMoveEvent();
        return dispatchCharTyped(Minecraft.getInstance(), moveEvent.getMouseX(), moveEvent.getMouseY(), codePoint, modifiers);
    }

    @Override
    public boolean isMouseOver(double mouseX, double mouseY) {
        return MGuiElement.super.mouseHover(Minecraft.getInstance(), (int) mouseX, (int) mouseY);
    }

    @Override
    public void playDownSound(SoundManager handler) {
        MGuiElement.super.playPressSound(handler);
    }

    @Override
    public void setWidth(int width) {
        getLogger().atWarn()
                .withPrefix(LogPrefixes.GUI_LAYOUT)
                .withStyle(ConsoleColor.YELLOW_BG)
                .log("Width cannot be setup directly to MGuiElement." +
                        " It set now, but actual element size will be updated on the next gui size calculation.");
        this.width = width;
    }

    @Override
    protected final void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
        dispatchDraw(guiGraphics, Minecraft.getInstance(), mouseX, mouseY, partialTicks);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput narrationElementOutput) {
        defaultButtonNarrationText(narrationElementOutput);
    }

    @Override
    public int getPackedFGColour() {
        return GuiPlatformBridge.getInstance().getPackedFGColor(this);
    }
}