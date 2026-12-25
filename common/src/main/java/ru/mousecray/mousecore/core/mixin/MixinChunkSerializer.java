/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.core.mixin;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ImposterProtoChunk;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.chunk.storage.ChunkSerializer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.mousecray.mousecore.api.minecraft.achor.MouseAnchors;

@Mixin(ChunkSerializer.class)
public abstract class MixinChunkSerializer {
    @Inject(method = "write", at = @At("RETURN"))
    private static void mousecore$writeChunkAnchors(
            ServerLevel level, ChunkAccess chunk, CallbackInfoReturnable<CompoundTag> cir
    ) {
        ChunkAccess target = chunk instanceof ImposterProtoChunk imposter ? imposter.getWrapped() : chunk;
        if (target instanceof LevelChunk levelChunk) {
            MouseAnchors.writeChunkAnchors(levelChunk, cir.getReturnValue());
        }
    }

    @Inject(method = "read", at = @At("RETURN"))
    private static void mousecore$readChunkAnchors(
            ServerLevel level, PoiManager poiManager, ChunkPos pos, CompoundTag tag, CallbackInfoReturnable<ProtoChunk> cir
    ) {
        if (cir.getReturnValue() instanceof ImposterProtoChunk imposter) {
            MouseAnchors.readChunkAnchors(imposter.getWrapped(), tag);
        }
    }
}