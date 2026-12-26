/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.event.client.render;

import net.minecraft.client.Camera;
import ru.mousecray.mousecore.api.arch.event.MouseEvent;
import ru.mousecray.mousecore.api.utils.MouseSide;

public class MouseViewportComputeCameraAnglesEvent extends MouseEvent {
    private final Camera camera;
    private final double partialTick;
    private       float  yaw;
    private       float  pitch;
    private       float  roll;

    public MouseViewportComputeCameraAnglesEvent(Camera camera, double partialTick, float yaw, float pitch, float roll) {
        this.camera = camera;
        this.partialTick = partialTick;
        this.yaw = yaw;
        this.pitch = pitch;
        this.roll = roll;
    }

    @Override public MouseSide getSide() { return MouseSide.CLIENT; }

    public Camera getCamera()            { return camera; }
    public double getPartialTick()       { return partialTick; }
    public float getYaw()                { return yaw; }
    public void setYaw(float yaw)        { this.yaw = yaw; }
    public float getPitch()              { return pitch; }
    public void setPitch(float pitch)    { this.pitch = pitch; }
    public float getRoll()               { return roll; }
    public void setRoll(float roll)      { this.roll = roll; }
}