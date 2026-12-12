/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.event;

import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.event.lifecycle.FMLLoadCompleteEvent;
import ru.mousecray.mousecore.core.arch.load.MouseLoadProgress;

public final class ForgeModLifecycleEvents {
    @SubscribeEvent
    public void onLoadComplete(FMLLoadCompleteEvent event) {
        MouseLoadProgress.finishAllMods();
    }
}