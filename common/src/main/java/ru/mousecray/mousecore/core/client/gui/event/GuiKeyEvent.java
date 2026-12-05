/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.core.client.gui.event;

import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import ru.mousecray.mouseproject.api.client.gui.MGuiElement;

@SideOnly(Side.CLIENT)
public class GuiKeyEvent<T extends MGuiElement<T>> extends GuiEvent<T> {
    private char typedChar;
    private int  keyCode;

    void setTypedChar(char typedChar) { this.typedChar = typedChar; }
    public char getTypedChar()        { return typedChar; }
    void setKeyCode(int keyCode)      { this.keyCode = keyCode; }
    public int getKeyCode()           { return keyCode; }
}