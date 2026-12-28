/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.core.client.gui.control;

import ru.mousecray.mousecore.core.client.gui.component.lang.MGuiString;
import ru.mousecray.mousecore.core.client.gui.component.texture.MGuiTexturePack;
import ru.mousecray.mousecore.core.client.gui.control.base.MGuiBaseTextField;
import ru.mousecray.mousecore.core.client.gui.dim.GuiShape;
import ru.mousecray.mousecore.core.client.gui.dim.GuiVector;

import javax.annotation.ParametersAreNonnullByDefault;

import static ru.mousecray.mousecore.core.client.gui.MGuiStaticData.CONTROLS_TEXTURES;
import static ru.mousecray.mousecore.core.client.gui.MGuiStaticData.CONTROLS_TEXTURES_SIZE;

@ParametersAreNonnullByDefault
public class MGuiSimpleField extends MGuiBaseTextField<MGuiSimpleField> {
    public MGuiSimpleField(GuiShape shape, MGuiString placeholder) {
        super(shape, placeholder);
        setTexturePack(MGuiTexturePack.Builder
                .create(
                        CONTROLS_TEXTURES, CONTROLS_TEXTURES_SIZE,
                        GuiVector.of(104, 0), GuiVector.of(80, 10)
                )
                .addTexture(0)
                .build());
    }
}