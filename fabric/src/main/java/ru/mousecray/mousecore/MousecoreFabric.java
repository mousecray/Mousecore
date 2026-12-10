/*******************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 ******************************************************************************/

package ru.mousecray.mousecore;

import net.fabricmc.api.ModInitializer;
import ru.mousecray.mousecore.api.log.ConsoleColor;
import ru.mousecray.mousecore.api.log.LogPrefixes;
import ru.mousecray.mousecore.core.Mousecore;
import ru.mousecray.mousecore.event.PlayerEvents;
import ru.mousecray.mousecore.event.ServerEvents;

public class MousecoreFabric implements ModInitializer {
    private static Mousecore mousecore;

    @Override
    public void onInitialize() {
        Mousecore.getInstance().getLogger().atInfo()
                .withPrefix(LogPrefixes.INIT)
                .withStyle(ConsoleColor.GREEN_BG)
                .log("Initialize Fabric library");

        PlayerEvents.registerAll();
        ServerEvents.registerAll();

        mousecore = Mousecore.getInstance();
    }

    public static Mousecore getMousecore() { return mousecore; }
}
