/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.content;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import ru.mousecray.mousecore.api.arch.content.build.BlockBuilder;
import ru.mousecray.mousecore.api.arch.content.build.ItemBuilder;
import ru.mousecray.mousecore.api.arch.content.build.MCContext;
import ru.mousecray.mousecore.core.mixin.BlockBehaviourAccessor;
import ru.mousecray.mousecore.core.mixin.PropertiesAccessor;

import javax.annotation.Nullable;

public abstract class MouseBlock extends Block {
    @Nullable
    private final CreativeModeTab tab;

    public MouseBlock(MCContext context) {
        super(BlockBehaviour.Properties.of());

        BlockBuilder b = BlockBuilder.create();
        createProperties(b, context);
        BlockBuilder.BlockBuilderResult r = b.build();

        BlockBehaviourAccessor acc = (BlockBehaviourAccessor) this;

        acc.mousecore$setHasCollision(r.hasCollision());
        acc.mousecore$setExplosionResistance(r.getExplosionResistance());
        acc.mousecore$setIsRandomlyTicking(r.isRandomlyTicking());
        acc.mousecore$setSoundType(r.getSoundType());
        acc.mousecore$setFriction(r.getFriction());
        acc.mousecore$setSpeedFactor(r.getSpeedFactor());
        acc.mousecore$setJumpFactor(r.getJumpFactor());
        acc.mousecore$setDynamicShape(false);
        acc.mousecore$setRequiredFeatures(r.getRequiredFeatures());
        acc.mousecore$setDrops(r.getDrops());

        BlockBehaviour.Properties props = acc.mousecore$getProperties();
        props.mapColor(r.getMapColor());
        if (!r.hasCollision()) props.noCollission();
        else if (!r.canOcclude()) props.noOcclusion();
        props.sound(r.getSoundType());
        props.lightLevel(r.getLightEmission());
        props.destroyTime(r.getDestroyTime());
        props.explosionResistance(r.getExplosionResistance());
        if (r.requiresCorrectToolForDrops()) props.requiresCorrectToolForDrops();
        if (r.isRandomlyTicking()) props.randomTicks();
        props.friction(r.getFriction());
        props.speedFactor(r.getSpeedFactor());
        props.jumpFactor(r.getJumpFactor());
        if (r.isAir()) props.air();
        if (r.ignitedByLava()) props.ignitedByLava();
        if (r.liquid()) props.liquid();
        if (r.forceSolidOn()) props.forceSolidOn();
        props.pushReaction(r.getPushReaction());
        if (!r.spawnParticlesOnBreak()) props.noParticlesOnBreak();
        props.instrument(r.getInstrument());
        if (r.isReplaceable()) props.replaceable();
        ((PropertiesAccessor) acc.mousecore$getProperties()).mousecore$setRequiredFeatures(r.getRequiredFeatures());

        tab = r.getCreativeTab();
    }

    public abstract void createProperties(BlockBuilder b, MCContext context);

    @Nullable public final CreativeModeTab getCreativeTab() { return tab; }

    public BlockItem createBlockItem() {
        return new MouseBlockItem(this, MCContext.create(this).build()) {
            @Override
            public void createProperties(ItemBuilder b, MCContext context) {
                createBlockItemProperties(b, context);
            }
        };
    }

    public void createBlockItemProperties(ItemBuilder b, MCContext context) { }

    @Nullable
    public ResourceLocation getBlockModelLocation(ResourceLocation blockId) {
        return ResourceLocation.fromNamespaceAndPath(blockId.getNamespace(), "block/" + blockId.getPath());
    }

    @Nullable
    public ResourceLocation getItemModelLocation(ResourceLocation blockId) {
        return ResourceLocation.fromNamespaceAndPath(blockId.getNamespace(), "item/" + blockId.getPath());
    }
}