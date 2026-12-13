/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.arch.content;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraftforge.client.extensions.common.IClientMobEffectExtensions;
import ru.mousecray.mousecore.api.arch.content.plug.PassMobEffect;

import java.util.function.Consumer;

public class ForgePassMobEffect extends PassMobEffect {
    @Override
    public void initializeClient(Consumer<IClientMobEffectExtensions> consumer) {
        consumer.accept(new IClientMobEffectExtensions() {
            @Override public boolean isVisibleInInventory(MobEffectInstance instance) { return false; }
            @Override public boolean isVisibleInGui(MobEffectInstance instance)       { return false; }
        });
    }
}