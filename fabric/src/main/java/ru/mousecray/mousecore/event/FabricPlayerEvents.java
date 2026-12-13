/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.event;

import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import ru.mousecray.mousecore.api.minecraft.achor.MouseAnchors;
import ru.mousecray.mousecore.nbt.PersistentDataHolder;

public class FabricPlayerEvents {
    public static void registerAll() {
        ServerPlayerEvents.COPY_FROM.register(FabricPlayerEvents::onPlayerCopy);
    }

    private static void onPlayerCopy(ServerPlayer oldPlayer, ServerPlayer newPlayer, boolean alive) {
        MouseAnchors.flush(oldPlayer);

        CompoundTag oldData = ((PersistentDataHolder) oldPlayer).mousecore$getPersistentDataOrNull();
        if (oldData != null && !oldData.isEmpty()) ((PersistentDataHolder) newPlayer).mousecore$getOrCreatePersistentData().merge(oldData.copy());

        MouseAnchors.onPlayerClone(oldPlayer, newPlayer, !alive);
    }
}