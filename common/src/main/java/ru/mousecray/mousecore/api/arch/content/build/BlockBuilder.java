/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.content.build;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.flag.FeatureFlag;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import ru.mousecray.mousecore.api.utils.MouseMath;
import ru.mousecray.mousecore.core.mixin.BlockBehaviourAccessor;
import ru.mousecray.mousecore.core.mixin.PropertiesAccessor;

import javax.annotation.Nullable;
import java.util.function.Function;
import java.util.function.ToIntFunction;

public final class BlockBuilder {
    private           Function<BlockState, MapColor> mapColor              = s -> MapColor.NONE;
    private           boolean                        hasCollision          = true;
    private           SoundType                      soundType             = SoundType.STONE;
    private           ToIntFunction<BlockState>      lightEmission         = s -> 0;
    private           float                          explosionResistance;
    private           float                          destroyTime;
    private           boolean                        requiresCorrectToolForDrops;
    private           boolean                        isRandomlyTicking;
    private           float                          friction              = 0.6f;
    private           float                          speedFactor           = 1.0f;
    private           float                          jumpFactor            = 1.0f;
    @Nullable private ResourceLocation               drops;
    private           boolean                        canOcclude            = true;
    private           boolean                        isAir;
    private           boolean                        ignitedByLava;
    private           boolean                        liquid;
    private           boolean                        forceSolidOn;
    private           PushReaction                   pushReaction          = PushReaction.NORMAL;
    private           boolean                        spawnParticlesOnBreak = true;
    private           NoteBlockInstrument            instrument            = NoteBlockInstrument.HARP;
    private           boolean                        replaceable;
    private           FeatureFlagSet                 requiredFeatures      = FeatureFlags.VANILLA_SET;
    @Nullable private CreativeModeTab                tab;

    private BlockBuilder()              { }
    public static BlockBuilder create() { return new BlockBuilder(); }

    public void setStrength(float destroy, float resistance) {
        destroyTime = destroy;
        explosionResistance = Math.max(0, resistance);
    }

    public void setStrength(float strength)                       { setStrength(strength, strength); }
    public void setDestroyTime(float time)                        { destroyTime = time; }
    public void setExplosionResistance(float resistance)          { explosionResistance = MouseMath.max(0, resistance); }
    public void setSound(SoundType sound)                         { soundType = sound; }
    public void setMapColor(MapColor color)                       { mapColor = s -> color; }
    public void setMapColor(Function<BlockState, MapColor> color) { mapColor = color; }
    public void setLightLevel(ToIntFunction<BlockState> level)    { lightEmission = level; }
    public void setRequiresCorrectTool()                          { requiresCorrectToolForDrops = true; }
    public void setRandomTicks()                                  { isRandomlyTicking = true; }
    public void setFriction(float friction)                       { this.friction = friction; }
    public void setSpeedFactor(float factor)                      { speedFactor = factor; }
    public void setJumpFactor(float factor)                       { jumpFactor = factor; }
    public void setDrops(@Nullable ResourceLocation dropsLoc)     { drops = dropsLoc; }
    public void setNoOcclusion()                                  { canOcclude = false; }
    public void setAir()                                          { isAir = true; }
    public void setIgnitedByLava()                                { ignitedByLava = true; }
    public void setLiquid()                                       { liquid = true; }
    public void setForceSolidOn()                                 { forceSolidOn = true; }
    public void setPushReaction(PushReaction reaction)            { pushReaction = reaction; }
    public void setNoParticlesOnBreak()                           { spawnParticlesOnBreak = false; }
    public void setInstrument(NoteBlockInstrument instrument)     { this.instrument = instrument; }
    public void setReplaceable()                                  { replaceable = true; }
    public void setRequiredFeatures(FeatureFlag... flags)         { requiredFeatures = FeatureFlags.REGISTRY.subset(flags); }
    public void setCreativeTab(CreativeModeTab tab)               { this.tab = tab; }

    public void setNoCollision() {
        hasCollision = false;
        canOcclude = false;
    }

    public void copyFrom(BlockBehaviour source) {
        BlockBehaviourAccessor acc = (BlockBehaviourAccessor) source;
        copyFrom(acc.mousecore$getProperties());
    }

    public void copyFrom(BlockBehaviour.Properties source) {
        PropertiesAccessor p = (PropertiesAccessor) source;
        mapColor = p.mousecore$getMapColor();
        hasCollision = p.mousecore$getHasCollision();
        soundType = p.mousecore$getSoundType();
        lightEmission = p.mousecore$getLightEmission();
        explosionResistance = p.mousecore$getExplosionResistance();
        destroyTime = p.mousecore$getDestroyTime();
        requiresCorrectToolForDrops = p.mousecore$getRequiresCorrectToolForDrops();
        isRandomlyTicking = p.mousecore$getIsRandomlyTicking();
        friction = p.mousecore$getFriction();
        speedFactor = p.mousecore$getSpeedFactor();
        jumpFactor = p.mousecore$getJumpFactor();
        drops = p.mousecore$getDrops();
        canOcclude = p.mousecore$getCanOcclude();
        isAir = p.mousecore$getIsAir();
        ignitedByLava = p.mousecore$getIgnitedByLava();
        liquid = p.mousecore$getLiquid();
        forceSolidOn = p.mousecore$getForceSolidOn();
        pushReaction = p.mousecore$getPushReaction();
        spawnParticlesOnBreak = p.mousecore$getSpawnParticlesOnBreak();
        instrument = p.mousecore$getInstrument();
        replaceable = p.mousecore$getReplaceable();
        requiredFeatures = p.mousecore$getRequiredFeatures();
    }

    public BlockBuilderResult build() { return new BlockBuilderResult(this); }

    public static final class BlockBuilderResult {
        private final BlockBuilder b;
        private BlockBuilderResult(BlockBuilder b)                           { this.b = b; }

        public Function<BlockState, MapColor> getMapColor()                  { return b.mapColor; }
        public boolean hasCollision()                                        { return b.hasCollision; }
        public SoundType getSoundType()                                      { return b.soundType; }
        public ToIntFunction<BlockState> getLightEmission()                  { return b.lightEmission; }
        public float getExplosionResistance()                                { return b.explosionResistance; }
        public float getDestroyTime()                                        { return b.destroyTime; }
        public boolean requiresCorrectToolForDrops()                         { return b.requiresCorrectToolForDrops; }
        public boolean isRandomlyTicking()                                   { return b.isRandomlyTicking; }
        public float getFriction()                                           { return b.friction; }
        public float getSpeedFactor()                                        { return b.speedFactor; }
        public float getJumpFactor()                                         { return b.jumpFactor; }
        @Nullable public net.minecraft.resources.ResourceLocation getDrops() { return b.drops; }
        public boolean canOcclude()                                          { return b.canOcclude; }
        public boolean isAir()                                               { return b.isAir; }
        public boolean ignitedByLava()                                       { return b.ignitedByLava; }
        public boolean liquid()                                              { return b.liquid; }
        public boolean forceSolidOn()                                        { return b.forceSolidOn; }
        public PushReaction getPushReaction()                                { return b.pushReaction; }
        public boolean spawnParticlesOnBreak()                               { return b.spawnParticlesOnBreak; }
        public NoteBlockInstrument getInstrument()                           { return b.instrument; }
        public boolean isReplaceable()                                       { return b.replaceable; }
        public FeatureFlagSet getRequiredFeatures()                          { return b.requiredFeatures; }
        @Nullable public CreativeModeTab getCreativeTab()                    { return b.tab; }

        public BlockBehaviour.Properties toProperties() {
            BlockBehaviour.Properties p = BlockBehaviour.Properties.of()
                    .mapColor(b.mapColor)
                    .sound(b.soundType)
                    .lightLevel(b.lightEmission)
                    .destroyTime(b.destroyTime)
                    .explosionResistance(b.explosionResistance)
                    .friction(b.friction)
                    .speedFactor(b.speedFactor)
                    .jumpFactor(b.jumpFactor)
                    .pushReaction(b.pushReaction)
                    .instrument(b.instrument);

            if (!b.hasCollision) p.noCollission();
            else if (!b.canOcclude) p.noOcclusion();
            if (b.requiresCorrectToolForDrops) p.requiresCorrectToolForDrops();
            if (b.isRandomlyTicking) p.randomTicks();
            if (b.isAir) p.air();
            if (b.ignitedByLava) p.ignitedByLava();
            if (b.liquid) p.liquid();
            if (b.forceSolidOn) p.forceSolidOn();
            if (!b.spawnParticlesOnBreak) p.noParticlesOnBreak();
            if (b.replaceable) p.replaceable();

            ((PropertiesAccessor) p).mousecore$setRequiredFeatures(b.requiredFeatures);
            return p;
        }
    }
}