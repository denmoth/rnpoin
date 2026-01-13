package com.denmoth.rnpoin.commands;

import com.denmoth.rnpoin.world.RegionManager;
import com.denmoth.rnpoin.world.RegionNameGenerator;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.biome.Biome;

public class RegionDebugCommand {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("rnpoin")
                .then(Commands.literal("debug")
                        .executes(ctx -> {
                            ServerPlayer p = ctx.getSource().getPlayer();
                            if (p != null) tickDebugViz(p);
                            return 1;
                        })));
    }

    public static void tickDebugViz(ServerPlayer player) {
        BlockPos pos = player.blockPosition();
        Holder<Biome> biomeHolder = player.level().getBiome(pos);
        String key = biomeHolder.unwrapKey().map(k->k.location().toString()).orElse("?");

        long zoneId = RegionManager.getZoneSeed(pos.getX(), pos.getZ());
        long nameSeed = zoneId ^ (key.hashCode() * 31L);

        String name = RegionNameGenerator.generateName(biomeHolder, nameSeed);

        player.displayClientMessage(Component.literal("Region: " + name).withStyle(ChatFormatting.YELLOW), true);
    }
}