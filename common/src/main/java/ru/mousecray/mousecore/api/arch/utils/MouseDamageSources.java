package ru.mousecray.mousecore.api.arch.utils;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class MouseDamageSources {
    private static final Map<DamageType, ResourceKey<DamageType>> REGISTERED_KEYS = new ConcurrentHashMap<>();

    private MouseDamageSources() { }

    public static void bind(DamageType type, ResourceKey<DamageType> key) {
        REGISTERED_KEYS.put(type, key);
    }

    public static ResourceKey<DamageType> key(ResourceLocation id) {
        return ResourceKey.create(Registries.DAMAGE_TYPE, id);
    }

    public static ResourceKey<DamageType> key(String modId, String path) {
        return key(ResourceLocation.fromNamespaceAndPath(modId, path));
    }

    public static Holder<DamageType> holder(Level level, DamageType type) {
        ResourceKey<DamageType> key = REGISTERED_KEYS.get(type);
        if (key != null) {
            var opt = level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolder(key);
            if (opt.isPresent()) return opt.get();
        }
        return Holder.direct(type);
    }

    public static Holder<DamageType> holder(Level level, ResourceKey<DamageType> key) {
        return level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(key);
    }

    public static DamageSource of(Level level, DamageType type) {
        return new DamageSource(holder(level, type));
    }

    public static DamageSource of(Level level, DamageType type, @Nullable Entity directEntity) {
        return new DamageSource(holder(level, type), directEntity);
    }

    public static DamageSource of(Level level, DamageType type, @Nullable Entity directEntity, @Nullable Entity causingEntity) {
        return new DamageSource(holder(level, type), directEntity, causingEntity);
    }

    public static DamageSource of(Level level, DamageType type, Vec3 pos) {
        return new DamageSource(holder(level, type), pos);
    }

    public static DamageSource of(Level level, ResourceKey<DamageType> key) {
        return new DamageSource(holder(level, key));
    }

    public static DamageSource of(Level level, ResourceKey<DamageType> key, @Nullable Entity directEntity) {
        return new DamageSource(holder(level, key), directEntity);
    }

    public static DamageSource of(Level level, ResourceKey<DamageType> key, @Nullable Entity directEntity, @Nullable Entity causingEntity) {
        return new DamageSource(holder(level, key), directEntity, causingEntity);
    }

    public static DamageSource of(Level level, ResourceKey<DamageType> key, Vec3 pos) {
        return new DamageSource(holder(level, key), pos);
    }
}