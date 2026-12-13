package ru.mousecray.mousecore.arch.ctx.client;

import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import ru.mousecray.mousecore.api.arch.ctx.client.MouseScreenContext;
import ru.mousecray.mousecore.core.arch.content.MouseClientScreens;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Function;
import java.util.function.Supplier;

public final class ForgeScreenContext implements MouseScreenContext {
    private static final List<Runnable> ACTIONS = new CopyOnWriteArrayList<>();
    private final        String         modId;

    public ForgeScreenContext(String modId)           { this.modId = modId; }

    @Override public ResourceLocation id(String path) { return ResourceLocation.fromNamespaceAndPath(modId, path); }

    @Override
    public <M extends AbstractContainerMenu, U extends Screen & MenuAccess<M>> void createScreen(
            MenuType<? extends M> type, MenuScreens.ScreenConstructor<M, U> factory) {
        ACTIONS.add(() -> MenuScreens.register(type, factory));
    }

    @Override
    public void createScreen(ResourceLocation id, Supplier<Screen> factory) {
        MouseClientScreens.register(id, buf -> factory.get());
    }

    @Override
    public void createScreen(ResourceLocation id, Function<FriendlyByteBuf, Screen> factory) {
        MouseClientScreens.register(id, factory);
    }

    public static void flush(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            for (Runnable action : ACTIONS) action.run();
            ACTIONS.clear();
        });
    }
}