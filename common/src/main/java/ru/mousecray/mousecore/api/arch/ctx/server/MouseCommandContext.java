/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.ctx.server;

import net.minecraft.resources.ResourceLocation;
import ru.mousecray.mousecore.api.arch.utils.CommandBuilder;

public interface MouseCommandContext {
    void createCommand(ResourceLocation id, CommandBuilder builder);
}