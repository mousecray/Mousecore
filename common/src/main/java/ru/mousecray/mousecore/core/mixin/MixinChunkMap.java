/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.core.mixin;

import net.minecraft.network.protocol.game.ClientboundLevelChunkWithLightPacket;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import org.apache.commons.lang3.mutable.MutableObject;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.mousecray.mousecore.api.minecraft.achor.MouseAnchors;

@Mixin(ChunkMap.class)
public abstract class MixinChunkMap {
    @Inject(method = "playerLoadedChunk", at = @At("TAIL"))
    private void mousecore$onPlayerLoadedChunk(
            ServerPlayer player,
            MutableObject<ClientboundLevelChunkWithLightPacket> packetCache,
            LevelChunk chunk,
            CallbackInfo ci
    ) {
        MouseAnchors.syncAll(chunk, player);
        for (BlockEntity be : chunk.getBlockEntities().values()) MouseAnchors.syncAll(be, player);
    }
}