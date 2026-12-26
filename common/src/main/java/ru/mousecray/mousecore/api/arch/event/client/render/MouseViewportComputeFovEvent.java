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

public class MouseViewportComputeFovEvent extends MouseEvent {
    private final Camera camera;
    private final double partialTick;
    private       double fov;

    public MouseViewportComputeFovEvent(Camera camera, double partialTick, double fov) {
        this.camera = camera;
        this.partialTick = partialTick;
        this.fov = fov;
    }

    @Override public MouseSide getSide() { return MouseSide.CLIENT; }

    public Camera getCamera()            { return camera; }
    public double getPartialTick()       { return partialTick; }
    public double getFov()               { return fov; }
    public void setFov(double fov)       { this.fov = fov; }
}