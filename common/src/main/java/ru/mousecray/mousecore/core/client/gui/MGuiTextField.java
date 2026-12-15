/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.core.client.gui;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.SharedConstants;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;
import ru.mousecray.mousecore.api.anno.MethodReturnsNonnullByDefault;
import ru.mousecray.mousecore.api.log.ConsoleColor;
import ru.mousecray.mousecore.api.log.LogPrefixes;
import ru.mousecray.mousecore.api.platform.GuiPlatformBridge;
import ru.mousecray.mousecore.core.client.gui.component.MGuiRenderHelper;
import ru.mousecray.mousecore.core.client.gui.component.color.MColorBuffer;
import ru.mousecray.mousecore.core.client.gui.component.color.MGuiColorPack;
import ru.mousecray.mousecore.core.client.gui.component.lang.MGuiString;
import ru.mousecray.mousecore.core.client.gui.component.sound.MSoundSourceType;
import ru.mousecray.mousecore.core.client.gui.component.state.MGuiElementState;
import ru.mousecray.mousecore.core.client.gui.dim.GuiShape;
import ru.mousecray.mousecore.core.client.gui.dim.IGuiShape;
import ru.mousecray.mousecore.core.client.gui.dim.MutableGuiShape;
import ru.mousecray.mousecore.core.client.gui.dim.MutableGuiVector;
import ru.mousecray.mousecore.core.client.gui.event.*;
import ru.mousecray.mousecore.core.client.gui.misc.FontSize;
import ru.mousecray.mousecore.core.client.gui.misc.MoveDirection;

import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import java.util.Objects;

import static ru.mousecray.mousecore.core.client.gui.event.GuiEventFactory.pushMouseClickEvent;
import static ru.mousecray.mousecore.core.client.gui.event.GuiEventFactory.pushTextTypedEvent;

@ParametersAreNonnullByDefault
@MethodReturnsNonnullByDefault
public abstract class MGuiTextField<T extends MGuiTextField<T>> extends EditBox implements MGuiElement<T> {
    protected final MGuiElementCore<T>   core;
    private final   GuiTextTypedEvent<T> textTypedEvent = new GuiTextTypedEvent<>();

    protected MGuiString placeholder = MGuiString.EMPTY();

    protected MGuiColorPack placeholderColorPack = MGuiColorPack.TEXT_FIELD_PLACEHOLDER();
    protected MGuiColorPack cursorColorPack      = MGuiColorPack.TEXT_FIELD_CURSOR();
    protected MGuiColorPack selectionColorPack   = MGuiColorPack.TEXT_FIELD_SELECTION();

    private boolean hasSelection = false;
    private int     id;

    public MGuiTextField(GuiShape shape) {
        super(
                Minecraft.getInstance().font, (int) shape.x(), (int) shape.y(),
                (int) shape.width(), (int) shape.height(), Component.empty()
        );
        core = new MGuiElementCore<>(shape);
        core.bindEvents(Minecraft.getInstance(), self());
        textTypedEvent.bind(Minecraft.getInstance(), self());

        setColorPack(MGuiColorPack.TEXT_FIELD_SIMPLE());

        getStateManager().setChangeListener(() -> {
            visible = !getStateManager().has(MGuiElementState.HIDDEN);
            active = !getStateManager().has(MGuiElementState.DISABLED);
            isHovered = getStateManager().has(MGuiElementState.HOVERED);
            super.setFocused(getStateManager().has(MGuiElementState.FOCUSED));
        });

        super.setBordered(true);
    }

    @SuppressWarnings("unchecked") @Override public T self() { return (T) this; }
    @Override public MGuiElementCore<T> getCore()            { return core; }
    @Override public void setId(int id)                      { this.id = id; }
    @Override public int getId()                             { return id; }

    @Override
    public void setGuiString(MGuiString guiString) {
        Objects.requireNonNull(guiString, "guiString cannot be null. Use MGuiString.EMPTY() instead.");
        String oldText      = getValue();
        int    oldCursor    = getCursorPosition();
        int    oldSelection = highlightPos;

        GuiMouseMoveEvent<T> moveEvent = getCore().getMoveEvent();
        pushTextTypedEvent(
                textTypedEvent, moveEvent.getMouseX(), moveEvent.getMouseY(),
                getCursorPosition(), highlightPos, oldText, guiString.get()
        );
        onAnyEventFire(textTypedEvent);

        if (!textTypedEvent.isCancelled()) {
            getCore().setGuiString(guiString);
            super.setValue(guiString.get());
        } else {
            getLogger().atDebug()
                    .withPrefix(LogPrefixes.GUI_EVENT)
                    .log("TextTypedEvent cancelled on {0}: \"{1}\" -> \"{2}\"",
                            getClass().getSimpleName(), textTypedEvent.getOldText(), textTypedEvent.getNewText());
            super.setValue(oldText);
            setCursorPosition(oldCursor);
            setHighlightPos(oldSelection);
        }
    }

    @Override
    public void setValue(String text) {
        setGuiString(MGuiString.simple(text));
    }

    public String getPlaceholder()                           { return placeholder.get(); }
    public void setPlaceholder(@Nullable String placeholder) { this.placeholder = MGuiString.simple(placeholder); }

    public void setPlaceholder(MGuiString placeholder) {
        Objects.requireNonNull(placeholder, "placeholder cannot be null. Use MGuiString.EMPTY() instead.");
        this.placeholder = placeholder;
    }

    public boolean isHasSelection()                { return hasSelection; }

    public MGuiColorPack getPlaceholderColorPack() { return placeholderColorPack; }

    public void setPlaceholderColorPack(MGuiColorPack colorPack) {
        Objects.requireNonNull(colorPack, "colorPack cannot be null. Use MGuiColorPack.EMPTY() instead.");
        placeholderColorPack = colorPack;
    }

    public MGuiColorPack getCursorColorPack() { return cursorColorPack; }

    public void setCursorColorPack(MGuiColorPack colorPack) {
        Objects.requireNonNull(colorPack, "colorPack cannot be null. Use MGuiColorPack.EMPTY() instead.");
        cursorColorPack = colorPack;
    }

    public MGuiColorPack getSelectionColorPack() { return selectionColorPack; }

    public void setSelectionColorPack(MGuiColorPack colorPack) {
        Objects.requireNonNull(colorPack, "colorPack cannot be null. Use MGuiColorPack.EMPTY() instead.");
        selectionColorPack = colorPack;
    }

    @Override
    public void setupShapeToVanilla(IGuiShape result) {
        x = (int) result.x();
        y = (int) result.y();
        width = (int) result.width();
        height = (int) result.height();
    }

    @Override
    public final boolean dispatchMousePressed(Minecraft mc, int mouseX, int mouseY, int mouseButton) {
        if (!getCalculatedShape().contains(mouseX, mouseY)) return false;
        if (!isEnabled() || !isVisible()) {
            dispatchPlaySound(mc, mc.getSoundManager(), MSoundSourceType.DISABLED);
            return false;
        }

        if (getStateManager().has(MGuiElementState.FAIL)) {
            dispatchPlaySound(mc, mc.getSoundManager(), MSoundSourceType.FAIL);
            return false;
        }

        hasSelection = checkIsOnText(mouseX, mouseY);
        if (hasSelection && mouseButton == 0) {
            setCursorPosition(getCharIndexAtMouse(mouseX));
            setHighlightPos(getCursorPosition());
        }

        getCore().setTickDown(0);
        getStateManager().add(MGuiElementState.PRESSED);

        GuiMouseClickEvent<T> pressEvent = getCore().getPressEvent();
        pushMouseClickEvent(pressEvent, mouseX, mouseY);
        onAnyEventFire(pressEvent);
        if (!pressEvent.isCancelled()) {
            dispatchPlaySound(mc, mc.getSoundManager(), MSoundSourceType.PRESS);
            onMousePressed(pressEvent);
        }
        return true;
    }

    @Override
    public final void dispatchMouseReleased(Minecraft mc, int mouseX, int mouseY, int state) {
        getCore().setTickDown(-1);
        hasSelection = false;
        getStateManager().remove(MGuiElementState.PRESSED);

        GuiMouseClickEvent<T> releaseEvent = getCore().getReleaseEvent();
        pushMouseClickEvent(releaseEvent, mouseX, mouseY);
        onAnyEventFire(releaseEvent);

        if (!releaseEvent.isCancelled()) {
            dispatchPlaySound(mc, mc.getSoundManager(), MSoundSourceType.RELEASE);
            onMouseReleased(releaseEvent);
            if (getCalculatedShape().contains(mouseX, mouseY)) {
                GuiMouseClickEvent<T> clickEvent = getCore().getClickEvent();
                pushMouseClickEvent(clickEvent, mouseX, mouseY);
                onAnyEventFire(clickEvent);
                if (!clickEvent.isCancelled()) {
                    dispatchPlaySound(mc, mc.getSoundManager(), MSoundSourceType.CLICK);
                    onClick(clickEvent);
                }
            }
        }
    }

    @Override
    public final boolean dispatchMouseDragged(Minecraft mc, int mouseX, int mouseY, @Nullable MoveDirection dir, int diffX, int diffY) {
        GuiMouseDragEvent<T> dragEvent = getCore().getDragEvent();
        int                  tickDown  = getCore().getTickDown();
        if (tickDown >= 0) {
            GuiEventFactory.pushMouseDragEvent(dragEvent, mouseX, mouseY, dir, diffX, diffY, tickDown);
            onAnyEventFire(dragEvent);

            if (!dragEvent.isCancelled()) {
                if (hasSelection) {
                    setHighlightPos(getCharIndexAtMouse(mouseX));
                    dragEvent.consume();
                }

                dispatchPlaySound(mc, mc.getSoundManager(), MSoundSourceType.DRAG);
                onMouseDragged(dragEvent);
            }
            return dragEvent.isConsumed();
        }
        return false;
    }

    @Override
    public final boolean dispatchKeyPressed(Minecraft mc, int mouseX, int mouseY, int keyCode, int scanCode, int modifiers) {
        if (!isFocused() || !isVisible()) return false;

        int   oldW  = width;
        float scale = getFontSize().getScale() * getTextScaleMultiplayer();
        width = (int) (getCalculatedInnerShape().width() / scale);

        boolean handled = super.keyPressed(keyCode, scanCode, modifiers);

        width = oldW;

        if (handled) {
            GuiKeyEvent<T> keyEvent = getCore().getKeyEvent();
            GuiEventFactory.pushKeyEvent(keyEvent, mouseX, mouseY, '\0', keyCode, scanCode, modifiers);
            onAnyEventFire(keyEvent);
            if (!keyEvent.isCancelled()) {
                dispatchPlaySound(mc, mc.getSoundManager(), MSoundSourceType.KEY_TYPED);
                onKeyPressed(keyEvent);
            }
            return keyEvent.isConsumed() || handled;
        }

        return false;
    }

    @Override
    public final boolean dispatchCharTyped(Minecraft mc, int mouseX, int mouseY, char codePoint, int modifiers) {
        if (!isFocused() || !isVisible()) return false;

        int   oldW  = width;
        float scale = getFontSize().getScale() * getTextScaleMultiplayer();
        width = (int) (getCalculatedInnerShape().width() / scale);

        boolean handled = super.charTyped(codePoint, modifiers);

        width = oldW;

        if (handled) {
            GuiKeyEvent<T> keyEvent = getCore().getKeyEvent();
            GuiEventFactory.pushKeyEvent(keyEvent, mouseX, mouseY, codePoint, 0, 0, modifiers);
            onAnyEventFire(keyEvent);
            if (!keyEvent.isCancelled()) {
                dispatchPlaySound(mc, mc.getSoundManager(), MSoundSourceType.KEY_TYPED);
                onCharTyped(keyEvent);
            }
            return keyEvent.isConsumed() || handled;
        }

        return false;
    }

    @Override
    public void onDrawText(GuiTickEvent<T> event) {
        GuiGraphics guiGraphics = event.getGuiGraphics();
        if (guiGraphics == null) return;

        if (getValue().isEmpty() && !isFocused() && placeholder.get() != null && !placeholder.get().isEmpty()) {
            Font fr     = getFontRenderer();
            int  pColor = placeholderColorPack.getCalculatedColor(getStateManager(), getPackedFGColour());

            FontSize fs           = getFontSize();
            float    scale        = fs.getScale() * getTextScaleMultiplayer();
            float    inverseScale = 1.0F / scale;

            MutableGuiShape  calculatedInnerShape = getCalculatedInnerShape();
            float            innerX               = calculatedInnerShape.x();
            float            innerY               = calculatedInnerShape.y();
            float            innerH               = calculatedInnerShape.height();
            MutableGuiVector offset               = getCore().getCalculatedTextOffsetTemp();

            float logicalX = (innerX + offset.x()) * inverseScale;
            float logicalY = (innerY + innerH / 2f + offset.y()) * inverseScale - (fr.lineHeight / 2f) * inverseScale;

            float textX = Math.round(logicalX * scale) / scale;
            float textY = Math.round(logicalY * scale) / scale;

            PoseStack pose = guiGraphics.pose();
            pose.pushPose();
            RenderSystem.texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST);
            RenderSystem.texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);
            pose.scale(scale, scale, 1.0F);

            MGuiRenderHelper.drawString(guiGraphics, fr, placeholder.get(), textX, textY, pColor, fs != FontSize.SMALL);

            pose.popPose();
        } else drawCustomTextLayer(event);
    }

    private void drawCustomTextLayer(GuiTickEvent<T> event) {
        GuiGraphics guiGraphics = event.getGuiGraphics();
        if (guiGraphics == null) return;

        float scale        = getFontSize().getScale() * getTextScaleMultiplayer();
        float inverseScale = 1.0F / scale;

        Font   fontRenderer = getFontRenderer();
        int    textColor    = getColorPack().getCalculatedColor(getStateManager());
        String fullText     = getValue();

        int cursorPos       = getCursorPosition() - displayPos;
        int selectionEndPos = highlightPos - displayPos;

        MutableGuiShape  calculatedInnerShape = getCalculatedInnerShape();
        float            innerX               = calculatedInnerShape.x();
        float            innerY               = calculatedInnerShape.y();
        float            innerH               = calculatedInnerShape.height();
        MutableGuiVector offset               = getCore().getCalculatedTextOffsetTemp();

        int scaledAvailableWidth = (int) (calculatedInnerShape.width() * inverseScale);

        float logicalX = (innerX + offset.x()) * inverseScale;
        float logicalY = (innerY + innerH / 2f + offset.y()) * inverseScale - (fontRenderer.lineHeight / 2f) * inverseScale;

        float textX = Math.round(logicalX * scale) / scale;
        float textY = Math.round(logicalY * scale) / scale;

        PoseStack pose = guiGraphics.pose();
        pose.pushPose();
        RenderSystem.texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST);
        RenderSystem.texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);
        pose.scale(scale, scale, 1.0F);

        String visibleText = fontRenderer.plainSubstrByWidth(fullText.substring(displayPos), scaledAvailableWidth);

        if (selectionEndPos < 0) selectionEndPos = 0;
        if (selectionEndPos > visibleText.length()) selectionEndPos = visibleText.length();

        boolean showCursor    = isFocused() && frame / 6 % 2 == 0 && cursorPos >= 0 && cursorPos <= visibleText.length();
        boolean isCursorAtEnd = getCursorPosition() < fullText.length() || fullText.length() >= getMaxLength();

        float  cursorX          = textX;
        String textBeforeCursor = null;
        if (!visibleText.isEmpty()) textBeforeCursor = cursorPos >= 0 && cursorPos <= visibleText.length()
                ? visibleText.substring(0, cursorPos) : visibleText;

        if (!visibleText.isEmpty()) cursorX = textX + fontRenderer.width(textBeforeCursor);

        if (cursorPos < 0) cursorX = textX;
        else if (cursorPos > visibleText.length()) cursorX = textX + (float) scaledAvailableWidth;
        else if (isCursorAtEnd) cursorX--;

        FontSize fontSize = getFontSize();
        if (!visibleText.isEmpty()) {
            float currentX = MGuiRenderHelper.drawString(
                    guiGraphics, fontRenderer, textBeforeCursor, textX, textY, textColor, fontSize != FontSize.SMALL
            );

            if (cursorPos >= 0 && cursorPos < visibleText.length()) MGuiRenderHelper.drawString(
                    guiGraphics, fontRenderer, visibleText.substring(cursorPos), currentX,
                    textY, textColor, fontSize != FontSize.SMALL
            );
        }

        if (showCursor) {
            int cursorColor = cursorColorPack.getCalculatedColor(getStateManager());
            if (isCursorAtEnd) MGuiRenderHelper.drawRect(
                    guiGraphics, cursorX, textY - 1, cursorX + 1, textY + 1 + fontRenderer.lineHeight, cursorColor
            );
            else MGuiRenderHelper.drawString(
                    guiGraphics, fontRenderer, "|", cursorX, textY, cursorColor, fontSize != FontSize.SMALL
            );
        }

        if (selectionEndPos != cursorPos) {
            float selectionEndX = textX + fontRenderer.width(visibleText.substring(0, selectionEndPos));
            float maxX          = textX + (float) scaledAvailableWidth;
            drawSelectionBox(
                    guiGraphics, cursorX, textY - 1, selectionEndX - 1,
                    textY + 1 + fontRenderer.lineHeight, textX, maxX
            );
        }

        pose.popPose();
    }

    private void drawSelectionBox(GuiGraphics guiGraphics, float startX, float startY, float endX, float endY, float minX, float maxX) {
        if (startX < endX) {
            float i = startX;
            startX = endX;
            endX = i;
        }
        if (startY < endY) {
            float j = startY;
            startY = endY;
            endY = j;
        }

        if (endX > maxX) endX = maxX;
        if (startX > maxX) startX = maxX;
        if (endX < minX) endX = minX;
        if (startX < minX) startX = minX;

        guiGraphics.flush();
        selectionColorPack.intToColor(getStateManager());
        MColorBuffer buf = selectionColorPack.getColorBuffer();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        RenderSystem.enableColorLogicOp();
        RenderSystem.logicOp(GlStateManager.LogicOp.OR_REVERSE);
        Matrix4f      matrix4f      = guiGraphics.pose().last().pose();
        BufferBuilder bufferbuilder = Tesselator.getInstance().getBuilder();
        bufferbuilder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        bufferbuilder.vertex(matrix4f, startX, endY, 0.0F).color(buf.getRed(), buf.getGreen(), buf.getBlue(), buf.getAlpha()).endVertex();
        bufferbuilder.vertex(matrix4f, endX, endY, 0.0F).color(buf.getRed(), buf.getGreen(), buf.getBlue(), buf.getAlpha()).endVertex();
        bufferbuilder.vertex(matrix4f, endX, startY, 0.0F).color(buf.getRed(), buf.getGreen(), buf.getBlue(), buf.getAlpha()).endVertex();
        bufferbuilder.vertex(matrix4f, startX, startY, 0.0F).color(buf.getRed(), buf.getGreen(), buf.getBlue(), buf.getAlpha()).endVertex();
        BufferUploader.drawWithShader(bufferbuilder.end());
        RenderSystem.disableColorLogicOp();
    }

    @Override
    public void onUpdate(GuiTickEvent<T> event) {
        MGuiElement.super.onUpdate(event);
        tick();
    }

    protected void onTextTyped(GuiTextTypedEvent<T> event) { }

    protected boolean checkIsOnText(int mouseX, int mouseY) {
        MutableGuiShape calculatedInnerShape = getCalculatedInnerShape();
        Font            fr                   = getFontRenderer();
        float           scale                = getFontSize().getScale();

        float centerY    = calculatedInnerShape.y() + calculatedInnerShape.height() / 2f + getCore().getCalculatedTextOffsetTemp().y();
        float halfHeight = (fr.lineHeight + 2) * scale / 2f;

        float textStartX = calculatedInnerShape.x() + getCore().getCalculatedTextOffsetTemp().x();
        float textEndX   = calculatedInnerShape.x() + calculatedInnerShape.width();

        return mouseX >= textStartX && mouseX <= textEndX && mouseY >= centerY - halfHeight && mouseY <= centerY + halfHeight;
    }

    protected int getCharIndexAtMouse(int mouseX) {
        Font  fr           = getFontRenderer();
        float scale        = getFontSize().getScale() * getTextScaleMultiplayer();
        float inverseScale = 1.0f / scale;

        MutableGuiShape calculatedInnerShape = getCalculatedInnerShape();
        float           textX                = calculatedInnerShape.x() + getCore().getCalculatedTextOffsetTemp().x();
        int             relX                 = (int) ((mouseX - textX) * inverseScale);

        String visibleText = fr.plainSubstrByWidth(
                getValue().substring(displayPos),
                (int) (calculatedInnerShape.width() * inverseScale)
        );
        return fr.plainSubstrByWidth(visibleText, relX).length() + displayPos;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int mouseButton) {
        return dispatchMousePressed(Minecraft.getInstance(), (int) mouseX, (int) mouseY, mouseButton);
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
    public final void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
        dispatchDraw(guiGraphics, Minecraft.getInstance(), mouseX, mouseY, partialTicks);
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

    public final void setEnableBackgroundDrawing(boolean enableBackgroundDrawing) {
        getLogger().atWarn()
                .withPrefix(LogPrefixes.GUI_RENDER)
                .withStyle(ConsoleColor.YELLOW_BG)
                .log("backgroundDrawing is permanently enabled for MGuiTextField. " +
                        "If you are attempting to set it manually, please keep in mind that doing so will have no addEffect.");
    }

    @Override
    public final void setBordered(boolean bordered) {
        getLogger().atWarn()
                .withPrefix(LogPrefixes.GUI_RENDER)
                .withStyle(ConsoleColor.YELLOW_BG)
                .log("bordered is permanently enabled for MGuiTextField. " +
                        "If you are attempting to set it manually, please keep in mind that doing so will have no addEffect.");
    }

    @Override
    public void insertText(String textToWrite) {
        GuiMouseMoveEvent<T> moveEvent = getCore().getMoveEvent();
        String               newText   = internalWriteText(textToWrite);
        pushTextTypedEvent(
                textTypedEvent, moveEvent.getMouseX(), moveEvent.getMouseY(),
                getCursorPosition(), highlightPos, getValue(), newText
        );
        onAnyEventFire(textTypedEvent);
        if (!textTypedEvent.isCancelled()) {
            onTextTyped(textTypedEvent);
        }
        if (!textTypedEvent.isCancelled()) {
            if (!textTypedEvent.isConsumed()) getCore().setGuiString(MGuiString.simple(newText));
            super.insertText(textToWrite);
        } else {
            getLogger().atDebug()
                    .withPrefix(LogPrefixes.GUI_EVENT)
                    .log("TextTypedEvent cancelled on {0}: \"{1}\" -> \"{2}\"",
                            getClass().getSimpleName(), textTypedEvent.getOldText(), textTypedEvent.getNewText());
        }
    }

    @Override
    public void deleteChars(int num) {
        if (!getValue().isEmpty()) {
            if (highlightPos != getCursorPosition()) {
                insertText("");
            } else {
                GuiMouseMoveEvent<T> moveEvent = getCore().getMoveEvent();
                String               newText   = internalDeleteFromCursor(num);
                pushTextTypedEvent(
                        textTypedEvent, moveEvent.getMouseX(), moveEvent.getMouseY(),
                        getCursorPosition(), highlightPos, getValue(), newText
                );
                onAnyEventFire(textTypedEvent);
                if (!textTypedEvent.isCancelled()) {
                    onTextTyped(textTypedEvent);
                }
                if (!textTypedEvent.isCancelled()) {
                    if (!textTypedEvent.isConsumed()) getCore().setGuiString(MGuiString.simple(newText));
                    super.deleteChars(num);
                } else {
                    getLogger().atDebug()
                            .withPrefix(LogPrefixes.GUI_EVENT)
                            .log("TextTypedEvent cancelled on {0}: \"{1}\" -> \"{2}\"",
                                    getClass().getSimpleName(), textTypedEvent.getOldText(), textTypedEvent.getNewText());
                }
            }
        }
    }

    private String internalWriteText(String textToWrite) {
        int    i  = Math.min(getCursorPosition(), highlightPos);
        int    j  = Math.max(getCursorPosition(), highlightPos);
        int    k  = getMaxLength() - getValue().length() - (i - j);
        String s1 = SharedConstants.filterText(textToWrite);
        int    l  = s1.length();

        if (k < l) s1 = s1.substring(0, k);

        return new StringBuilder(getValue()).replace(i, j, s1).toString();
    }

    private String internalDeleteFromCursor(int num) {
        if (!getValue().isEmpty()) {
            if (highlightPos != getCursorPosition()) return internalWriteText("");
            else {
                int i = Util.offsetByCodepoints(getValue(), getCursorPosition(), num);
                int j = Math.min(i, getCursorPosition());
                int k = Math.max(i, getCursorPosition());
                if (j != k) return new StringBuilder(getValue()).delete(j, k).toString();
                return getValue();
            }
        }
        return "";
    }

    @Override
    public void setHighlightPos(int position) {
        int textLength = getValue().length();

        if (position > textLength) position = textLength;
        if (position < 0) position = 0;

        highlightPos = position;

        Font fr = getFontRenderer();
        if (displayPos > textLength) {
            displayPos = textLength;
        }

        float scale                = getFontSize().getScale() * getTextScaleMultiplayer();
        int   scaledAvailableWidth = (int) (getCalculatedInnerShape().width() / scale);

        String s = fr.plainSubstrByWidth(getValue().substring(displayPos), scaledAvailableWidth);
        int    k = s.length() + displayPos;

        if (position == displayPos) {
            displayPos -= fr.plainSubstrByWidth(getValue(), scaledAvailableWidth, true).length();
        }

        if (position > k) displayPos += position - k;
        else if (position <= displayPos) displayPos -= displayPos - position;

        displayPos = Mth.clamp(displayPos, 0, textLength);
    }

    @Override public boolean isVisible() { return MGuiElement.super.isVisible(); }

    @Override
    public void setVisible(boolean isVisible) {
        if (isVisible) getStateManager().remove(MGuiElementState.HIDDEN);
        else getStateManager().add(MGuiElementState.HIDDEN);
    }

    @Override
    public int getPackedFGColour() {
        return GuiPlatformBridge.getInstance().getPackedFGColor(this);
    }
}