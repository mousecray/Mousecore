/*******************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 ******************************************************************************/

package ru.mousecray.mousecore;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import ru.mousecray.mousecore.api.log.ConsoleColor;
import ru.mousecray.mousecore.api.log.LogPrefixes;
import ru.mousecray.mousecore.api.utils.MouseStaticData;
import ru.mousecray.mousecore.core.Mousecore;
import ru.mousecray.mousecore.event.PlayerEvents;

@Mod(MouseStaticData.MOUSECORE_MOD_ID)
public class MousecoreForge {
    private static Mousecore mousecore;

    public MousecoreForge(FMLJavaModLoadingContext ignoredContext) {
        Mousecore.getInstance().getLogger().atInfo()
                .withPrefix(LogPrefixes.INIT)
                .withStyle(ConsoleColor.GREEN_BG)
                .log("Initialize Forge library");

        MinecraftForge.EVENT_BUS.register(new PlayerEvents());

        mousecore = Mousecore.getInstance();
    }

    public static Mousecore getMousecore() { return mousecore; }
}
