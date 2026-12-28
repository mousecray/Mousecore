/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.core.client.gui.control;

import ru.mousecray.mousecore.core.client.gui.component.lang.MGuiString;
import ru.mousecray.mousecore.core.client.gui.component.texture.MGuiTexturePack;
import ru.mousecray.mousecore.core.client.gui.control.base.MGuiBaseButton;
import ru.mousecray.mousecore.core.client.gui.dim.GuiShape;
import ru.mousecray.mousecore.core.client.gui.dim.GuiVector;
import ru.mousecray.mousecore.core.client.gui.dim.layout.GuiScaleRules;

import javax.annotation.ParametersAreNonnullByDefault;

import static ru.mousecray.mousecore.core.client.gui.MGuiStaticData.CONTROLS_TEXTURES;
import static ru.mousecray.mousecore.core.client.gui.MGuiStaticData.CONTROLS_TEXTURES_SIZE;
import static ru.mousecray.mousecore.core.client.gui.component.state.MGuiElementState.HOVERED;
import static ru.mousecray.mousecore.core.client.gui.component.state.MGuiElementState.PRESSED;
import static ru.mousecray.mousecore.core.client.gui.dim.layout.GuiScaleType.ORIGIN_VERTICAL;

@ParametersAreNonnullByDefault
public class MGuiCloseButton extends MGuiBaseButton<MGuiCloseButton> {
    public MGuiCloseButton(GuiShape shape) {
        super(shape, MGuiString.EMPTY());
        setTexturePack(MGuiTexturePack.Builder
                .create(
                        CONTROLS_TEXTURES, CONTROLS_TEXTURES_SIZE,
                        GuiVector.of(95, 0), GuiVector.of(9)
                )
                .addTexture(0)
                .addTexture(1, HOVERED)
                .addTexture(2, PRESSED)
                .build());
        setScaleRules(new GuiScaleRules(ORIGIN_VERTICAL));
    }
}