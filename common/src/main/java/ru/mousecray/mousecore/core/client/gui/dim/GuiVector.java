/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.core.client.gui.dim;

import ru.mousecray.mousecore.api.anno.FieldsAreNonnullByDefault;
import ru.mousecray.mousecore.api.anno.MethodReturnsNonnullByDefault;

import javax.annotation.ParametersAreNonnullByDefault;

@FieldsAreNonnullByDefault
@ParametersAreNonnullByDefault
@MethodReturnsNonnullByDefault
public final class GuiVector implements IGuiVector {
    public static final GuiVector ZERO = new GuiVector(0f, 0f);

    public static GuiVector of(float x, float y) {
        if (x == 0f && y == 0f) return ZERO;
        return new GuiVector(x, y);
    }

    @SuppressWarnings("SuspiciousNameCombination") public static GuiVector of(float x) { return of(x, x); }

    private final float x;
    private final float y;

    private GuiVector(float x, float y) {
        this.x = x;
        this.y = y;
    }

    public GuiVector(IGuiVector v)                            { this(v.x(), v.y()); }

    @Override public MutableGuiVector toMutable()             { return new MutableGuiVector(this); }
    @Override public GuiVector toImmutable()                  { return this; }

    @Override public float x()                                { return x; }
    @Override public float y()                                { return y; }

    @Override public GuiVector withX(float newX)              { return GuiVector.of(newX, y); }
    @Override public GuiVector withY(float newY)              { return GuiVector.of(x, newY); }
    @Override public IGuiVector withVector(IGuiVector newVec) { return GuiVector.of(newVec.x(), newVec.y()); }
    @Override public GuiVector add(IGuiVector other)          { return GuiVector.of(x + other.x(), y + other.y()); }
    @Override public GuiVector sub(IGuiVector other)          { return GuiVector.of(x - other.x(), y - other.y()); }
    @Override public GuiVector mul(float scalar)              { return GuiVector.of(x * scalar, y * scalar); }

    @Override
    public GuiVector div(float scalar) {
        if (scalar == 0f) throw new ArithmeticException("Division by zero");
        return GuiVector.of(x / scalar, y / scalar);
    }

    @Override public GuiVector mul(IGuiVector other) { return GuiVector.of(x * other.x(), y * other.y()); }

    @Override
    public GuiVector div(IGuiVector other) {
        if (other.x() == 0f || other.y() == 0f) throw new ArithmeticException("Division by zero");
        return GuiVector.of(x / other.x(), y / other.y());
    }

    public GuiVector add(float dx, float dy) { return GuiVector.of(x + dx, y + dy); }
    public GuiVector sub(float dx, float dy) { return GuiVector.of(x - dx, y - dy); }

    @Override public GuiVector copy()        { return GuiVector.of(x, y); }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof IGuiVector v)) return false;
        return Float.compare(v.x(), x) == 0 && Float.compare(v.y(), y) == 0;
    }

    @Override public int hashCode()    { return Float.floatToIntBits(x) * 31 + Float.floatToIntBits(y); }
    @Override public String toString() { return String.format("Vec(%.2f, %.2f)", x, y); }
}