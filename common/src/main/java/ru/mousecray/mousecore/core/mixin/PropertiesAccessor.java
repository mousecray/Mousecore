/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.core.mixin;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import javax.annotation.Nullable;
import java.util.function.Function;
import java.util.function.ToIntFunction;

@Mixin(BlockBehaviour.Properties.class)
public interface PropertiesAccessor {
    @Accessor("mapColor") Function<BlockState, MapColor> mousecore$getMapColor();
    @Accessor("hasCollision") boolean mousecore$getHasCollision();
    @Accessor("soundType") SoundType mousecore$getSoundType();
    @Accessor("lightEmission") ToIntFunction<BlockState> mousecore$getLightEmission();
    @Accessor("explosionResistance") float mousecore$getExplosionResistance();
    @Accessor("destroyTime") float mousecore$getDestroyTime();
    @Accessor("requiresCorrectToolForDrops") boolean mousecore$getRequiresCorrectToolForDrops();
    @Accessor("isRandomlyTicking") boolean mousecore$getIsRandomlyTicking();
    @Accessor("friction") float mousecore$getFriction();
    @Accessor("speedFactor") float mousecore$getSpeedFactor();
    @Accessor("jumpFactor") float mousecore$getJumpFactor();
    @Accessor("drops") @Nullable ResourceLocation mousecore$getDrops();
    @Accessor("canOcclude") boolean mousecore$getCanOcclude();
    @Accessor("isAir") boolean mousecore$getIsAir();
    @Accessor("ignitedByLava") boolean mousecore$getIgnitedByLava();
    @Accessor("liquid") boolean mousecore$getLiquid();
    @Accessor("forceSolidOn") boolean mousecore$getForceSolidOn();
    @Accessor("pushReaction") PushReaction mousecore$getPushReaction();
    @Accessor("spawnParticlesOnBreak") boolean mousecore$getSpawnParticlesOnBreak();
    @Accessor("instrument") NoteBlockInstrument mousecore$getInstrument();
    @Accessor("replaceable") boolean mousecore$getReplaceable();
    @Accessor("requiredFeatures") FeatureFlagSet mousecore$getRequiredFeatures();

    @Accessor("requiredFeatures") void mousecore$setRequiredFeatures(FeatureFlagSet set);
}