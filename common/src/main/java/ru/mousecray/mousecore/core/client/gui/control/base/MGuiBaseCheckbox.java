/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.core.client.gui.control.base;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import ru.mousecray.mousecore.core.client.gui.component.MGuiRenderHelper;
import ru.mousecray.mousecore.core.client.gui.component.lang.MGuiString;
import ru.mousecray.mousecore.core.client.gui.component.texture.MGuiTexture;
import ru.mousecray.mousecore.core.client.gui.dim.GuiShape;
import ru.mousecray.mousecore.core.client.gui.dim.MutableGuiShape;
import ru.mousecray.mousecore.core.client.gui.dim.MutableGuiVector;
import ru.mousecray.mousecore.core.client.gui.dim.layout.GuiScaleRules;
import ru.mousecray.mousecore.core.client.gui.event.GuiTickEvent;
import ru.mousecray.mousecore.core.client.gui.misc.FontSize;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.List;

import static org.lwjgl.opengl.GL11.*;
import static ru.mousecray.mousecore.core.client.gui.dim.layout.GuiScaleType.ORIGIN_VERTICAL;

@ParametersAreNonnullByDefault
public abstract class MGuiBaseCheckbox<T extends MGuiBaseCheckbox<T>> extends MGuiSelectableButton<T> {
    private final float boxOriginalWidth;

    public MGuiBaseCheckbox(GuiShape shape, MGuiString text, Font fontRenderer) {
        super(shape, text);
        setFontRenderer(fontRenderer);
        setShape(new GuiShape(
                shape.x(),
                shape.y(),
                fontRenderer.width(text.get()) + 2f + shape.width(),
                Math.max(shape.height(), fontRenderer.lineHeight)
        ));
        boxOriginalWidth = shape.width();
        setScaleRules(new GuiScaleRules(ORIGIN_VERTICAL));
        setGuiString(text);
    }

    @Override
    public void onDrawBackground(GuiTickEvent<T> event) {
        GuiGraphics guiGraphics = event.getGuiGraphics();
        if (guiGraphics == null) return;

        List<MGuiTexture> textures        = getTexturePack().getCalculatedTextures(getStateManager());
        MutableGuiShape   calculatedShape = getCalculatedShape();
        for (MGuiTexture texture : textures) {
            float scaleY  = calculatedShape.height() / Math.max(1f, getShape().height());
            float curBoxW = boxOriginalWidth * scaleY;

            float boxX = calculatedShape.x() + calculatedShape.width() - curBoxW;
            float boxY = calculatedShape.y();

            texture.draw(guiGraphics, boxX, boxY, curBoxW, calculatedShape.height());
        }
    }

    @Override
    public void onDrawText(GuiTickEvent<T> event) {
        GuiGraphics guiGraphics = event.getGuiGraphics();
        if (guiGraphics == null) return;

        String text = getText();
        if (!text.isEmpty()) {
            Font fontrenderer = event.getMc().font;
            int  color        = getColorPack().getCalculatedColor(getStateManager(), getPackedFGColour());

            float scale        = getFontSize().getScale() * getTextScaleMultiplayer();
            float inverseScale = 1.0F / scale;

            PoseStack pose = guiGraphics.pose();
            pose.pushPose();
            RenderSystem.texParameter(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_NEAREST);
            RenderSystem.texParameter(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_NEAREST);

            pose.scale(scale, scale, 1.0F);
            MutableGuiShape  calculatedInnerShape     = getCalculatedInnerShape();
            MutableGuiVector calculatedTextOffsetTemp = getCore().getCalculatedTextOffsetTemp();
            MGuiRenderHelper.drawString(
                    guiGraphics, fontrenderer, text,
                    (calculatedInnerShape.x()) * inverseScale + calculatedTextOffsetTemp.x() * inverseScale,
                    calculatedInnerShape.y() * inverseScale + calculatedInnerShape.height() * inverseScale /
                            2f - (fontrenderer.lineHeight) / 2f + calculatedTextOffsetTemp.y() * inverseScale,
                    color, getFontSize() != FontSize.SMALL
            );
            pose.popPose();
        }
    }

    @Override
    public void setGuiString(MGuiString guiString) {
        super.setGuiString(guiString);
        getShape().withWidth((float) getFontRenderer().width(guiString.get()) + 2f + boxOriginalWidth);
    }
}