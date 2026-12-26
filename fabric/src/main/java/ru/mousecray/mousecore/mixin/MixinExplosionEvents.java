/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.mixin;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.mousecray.mousecore.api.arch.event.MouseEventBus;
import ru.mousecray.mousecore.api.arch.event.level.MouseExplosionDetonateEvent;
import ru.mousecray.mousecore.api.arch.event.level.MouseExplosionStartEvent;

import javax.annotation.Nullable;
import java.util.List;

@Mixin(Explosion.class)
public abstract class MixinExplosionEvents {
    @Shadow @Final private Level                     level;
    @Shadow @Final private ObjectArrayList<BlockPos> toBlow;

    @Unique @Nullable private List<Entity> mousecore$affectedEntities;

    @Inject(method = "explode", at = @At("HEAD"), cancellable = true)
    private void mousecore$onExplodeStart(CallbackInfo ci) {
        if (!MouseEventBus.hasListeners(MouseExplosionStartEvent.class)) return;
        if (MouseEventBus.post(new MouseExplosionStartEvent(level, (Explosion) (Object) this)).isCanceled()) {
            ci.cancel();
        }
    }

    @Redirect(
            method = "explode",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/Level;getEntities(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/AABB;)Ljava/util/List;"
            )
    )
    private List<Entity> mousecore$captureAffectedEntities(Level world, @Nullable Entity exclude, AABB box) {
        List<Entity> list = world.getEntities(exclude, box);
        if (MouseEventBus.hasListeners(MouseExplosionDetonateEvent.class)) {
            mousecore$affectedEntities = list;
            MouseEventBus.post(new MouseExplosionDetonateEvent(world, (Explosion) (Object) this, list, toBlow));
        }
        return list;
    }
}