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
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

import javax.annotation.Nullable;

@Mixin(BlockBehaviour.class)
public interface BlockBehaviourAccessor {
    @Mutable @Accessor("hasCollision") void mousecore$setHasCollision(boolean v);
    @Mutable @Accessor("explosionResistance") void mousecore$setExplosionResistance(float v);
    @Mutable @Accessor("isRandomlyTicking") void mousecore$setIsRandomlyTicking(boolean v);
    @Mutable @Accessor("soundType") void mousecore$setSoundType(SoundType v);
    @Mutable @Accessor("friction") void mousecore$setFriction(float v);
    @Mutable @Accessor("speedFactor") void mousecore$setSpeedFactor(float v);
    @Mutable @Accessor("jumpFactor") void mousecore$setJumpFactor(float v);
    @Mutable @Accessor("dynamicShape") void mousecore$setDynamicShape(boolean v);
    @Mutable @Accessor("requiredFeatures") void mousecore$setRequiredFeatures(FeatureFlagSet v);
    @Accessor("drops") void mousecore$setDrops(@Nullable ResourceLocation v);
    @Accessor("properties") BlockBehaviour.Properties mousecore$getProperties();
}