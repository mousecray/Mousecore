/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.core.client.gui.event;

import ru.mousecray.mousecore.core.client.gui.MGuiElement;

public class GuiKeyEvent<T extends MGuiElement<T>> extends GuiEvent<T> {
    private char typedChar;
    private int  keyCode;
    private int  scanCode;
    private int  modifiers;

    void setTypedChar(char typedChar) { this.typedChar = typedChar; }
    public char getTypedChar()        { return typedChar; }
    void setKeyCode(int keyCode)      { this.keyCode = keyCode; }
    public int getKeyCode()           { return keyCode; }
    void setScanCode(int scanCode)    { this.scanCode = scanCode; }
    public int getScanCode()          { return scanCode; }
    void setModifiers(int modifiers)  { this.modifiers = modifiers; }
    public int getModifiers()         { return modifiers; }
}