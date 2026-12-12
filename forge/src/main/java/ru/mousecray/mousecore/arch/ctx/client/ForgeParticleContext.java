package ru.mousecray.mousecore.arch.ctx.client;

import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import ru.mousecray.mousecore.api.arch.ctx.client.MouseParticleContext;
import ru.mousecray.mousecore.api.arch.utils.SpriteParticleProvider;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;
import java.util.function.Supplier;

public final class ForgeParticleContext implements MouseParticleContext {
    private static final List<Consumer<RegisterParticleProvidersEvent>> ACTIONS = new CopyOnWriteArrayList<>();

    public ForgeParticleContext(String modId) { }

    @Override
    public <T extends ParticleOptions> void createParticleProvider(ParticleType<T> type, ParticleProvider<T> provider) {
        ACTIONS.add(event -> event.registerSpecial(type, provider));
    }

    @Override
    public <T extends ParticleOptions> void createParticleProvider(ParticleType<T> type, SpriteParticleProvider<T> provider) {
        ACTIONS.add(event -> event.registerSpriteSet(type, provider::create));
    }

    @Override
    public <T extends ParticleOptions> void createParticleProvider(ParticleType<T> type, Supplier<SpriteParticleProvider<T>> supplier) {
        ACTIONS.add(event -> event.registerSpriteSet(type, sprites -> supplier.get().create(sprites)));
    }

    public static void flush(RegisterParticleProvidersEvent event) {
        for (var action : ACTIONS) action.accept(event);
        ACTIONS.clear();
    }
}