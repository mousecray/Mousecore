/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.arch.ctx.server;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.resources.ResourceLocation;
import ru.mousecray.mousecore.api.arch.ctx.server.MouseCommandContext;
import ru.mousecray.mousecore.api.arch.utils.CommandBuilder;

import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class FabricCommandContext implements MouseCommandContext {

    private static final Map<String, FabricCommandContext> INSTANCES = new ConcurrentHashMap<>();

    private final Map<ResourceLocation, CommandBuilder> builders = new ConcurrentHashMap<>();

    public FabricCommandContext(String modId)                                        { INSTANCES.put(modId, this); }

    @Override public void createCommand(ResourceLocation id, CommandBuilder builder) { builders.put(id, builder); }

    public void flush(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext buildContext) {
        for (CommandBuilder builder : builders.values()) builder.build(dispatcher, buildContext);
    }

    public static Collection<FabricCommandContext> all() { return INSTANCES.values(); }
}