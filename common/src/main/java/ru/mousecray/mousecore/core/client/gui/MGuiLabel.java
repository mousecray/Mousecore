/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.core.client.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;
import org.lwjgl.opengl.GL11;
import ru.mousecray.mousecore.api.anno.MethodReturnsNonnullByDefault;
import ru.mousecray.mousecore.api.platform.GuiPlatformBridge;
import ru.mousecray.mousecore.core.client.gui.component.MGuiRenderHelper;
import ru.mousecray.mousecore.core.client.gui.component.color.MGuiColorPack;
import ru.mousecray.mousecore.core.client.gui.component.lang.MGuiString;
import ru.mousecray.mousecore.core.client.gui.component.state.MGuiElementState;
import ru.mousecray.mousecore.core.client.gui.dim.GuiShape;
import ru.mousecray.mousecore.core.client.gui.dim.IGuiShape;
import ru.mousecray.mousecore.core.client.gui.dim.MutableGuiShape;
import ru.mousecray.mousecore.core.client.gui.dim.MutableGuiVector;
import ru.mousecray.mousecore.core.client.gui.event.GuiTickEvent;
import ru.mousecray.mousecore.core.client.gui.misc.FontSize;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@ParametersAreNonnullByDefault
@MethodReturnsNonnullByDefault
public abstract class MGuiLabel<T extends MGuiLabel<T>> extends StringWidget implements MGuiElement<T> {
    protected final MGuiElementCore<T> core;
    protected final List<String>       labels = new ArrayList<>();
    private         boolean            centered;
    private         int                id;

    public MGuiLabel(GuiShape shape) {
        super(
                (int) shape.x(), (int) shape.y(),
                (int) shape.width(), (int) shape.height(),
                Component.empty(), Minecraft.getInstance().font
        );

        core = new MGuiElementCore<>(shape);
        core.bindEvents(Minecraft.getInstance(), self());

        getStateManager().setForbidden(MGuiElementState.FOCUSED, true);
        setColorPack(MGuiColorPack.LABEL_SIMPLE());

        getStateManager().setChangeListener(() -> {
            visible = !getStateManager().has(MGuiElementState.HIDDEN);
            isHovered = getStateManager().has(MGuiElementState.HOVERED);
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
        labels.clear();
        String[] split = guiString.get().split("\n");
        labels.addAll(Arrays.asList(split));
    }

    public void setCentered(boolean centered) {
        this.centered = centered;
        alignX = centered ? 0.5F : 0.0F;
    }

    public boolean isCentered() { return centered; }

    @Override
    public void setupShapeToVanilla(IGuiShape result) {
        x = (int) result.x();
        y = (int) result.y();
        width = (int) result.width();
        height = (int) result.height();
    }

    @Override
    public void onDrawText(GuiTickEvent<T> event) {
        GuiGraphics guiGraphics = event.getGuiGraphics();
        if (guiGraphics == null || labels.isEmpty()) return;

        Font     fr    = getFontRenderer();
        FontSize fs    = getFontSize();
        int      color = getColorPack().getCalculatedColor(getStateManager(), getPackedFGColour());

        float scale    = fs.getScale() * getTextScaleMultiplayer();
        float invScale = 1.0F / scale;

        MutableGuiShape calculatedInnerShape = getCalculatedInnerShape();
        float           innerX               = calculatedInnerShape.x();
        float           innerY               = calculatedInnerShape.y();
        float           innerW               = calculatedInnerShape.width();
        float           innerH               = calculatedInnerShape.height();

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();

        PoseStack pose = guiGraphics.pose();
        pose.pushPose();
        RenderSystem.texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST);
        RenderSystem.texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);
        pose.scale(scale, scale, 1.0F);

        MutableGuiVector calculatedTextOffsetTemp = getCore().getCalculatedTextOffsetTemp();
        float            totalTextHeight          = labels.size() * fr.lineHeight;
        float startY =
                (innerY + innerH / 2f) * invScale - (totalTextHeight / 2f) + calculatedTextOffsetTemp.y() * invScale;

        FontSize fontSize = getFontSize();
        for (int i = 0; i < labels.size(); i++) {
            String line  = labels.get(i);
            float  lineY = startY + (i * fr.lineHeight);

            if (centered) {
                MGuiRenderHelper.drawCenteredString(
                        guiGraphics, fr, line,
                        (innerX + innerW / 2f) * invScale + calculatedTextOffsetTemp.x() * invScale,
                        lineY,
                        color,
                        fs != FontSize.SMALL
                );
            } else {
                MGuiRenderHelper.drawString(
                        guiGraphics, fr, line,
                        innerX * invScale + calculatedTextOffsetTemp.x() * invScale,
                        lineY,
                        color, fontSize != FontSize.SMALL
                );
            }
        }

        pose.popPose();
        RenderSystem.disableBlend();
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
    public void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
        dispatchDraw(guiGraphics, Minecraft.getInstance(), mouseX, mouseY, partialTicks);
    }

    public T setCentered() {
        setCentered(true);
        return self();
    }

    @Override
    public int getPackedFGColour() {
        return GuiPlatformBridge.getInstance().getPackedFGColor(this);
    }
}
