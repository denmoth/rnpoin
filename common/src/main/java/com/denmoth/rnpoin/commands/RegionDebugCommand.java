package com.denmoth.rnpoin.commands;

import com.denmoth.rnpoin.world.RegionManager;
import com.denmoth.rnpoin.world.RegionNameGenerator;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.denmoth.rnpoin.world.RegionDataStorage;
import com.denmoth.rnpoin.platform.Services;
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
                        }))
                .then(Commands.literal("rename")
                        .requires(s -> s.hasPermission(2))
                        .then(Commands.argument("name", StringArgumentType.greedyString())
                                .executes(ctx -> {
                                    ServerPlayer p = ctx.getSource().getPlayerOrException();
                                    String newName = StringArgumentType.getString(ctx, "name");
                                    BlockPos pos = p.blockPosition();
                                    Holder<Biome> biomeHolder = p.serverLevel().getBiome(pos);
                                    String biomeKey = biomeHolder.unwrapKey().map(k -> k.location().toString()).orElse("unknown");
                                    long zoneId = RegionManager.getZoneSeed(pos.getX(), pos.getZ());
                                    String microId = RegionManager.getMicroRegionId(zoneId, biomeKey);

                                    RegionDataStorage storage = RegionDataStorage.get(p.serverLevel());
                                    storage.setRegionData(microId, newName, 0);
                                    Services.NETWORK.sendSyncPacketToAll(p.getServer(), storage.getAllData(), p.serverLevel().getSeed());
                                    
                                    ctx.getSource().sendSuccess(() -> Component.literal("Region renamed to: " + newName), true);
                                    return 1;
                                })))
                .then(Commands.literal("clear_name")
                        .requires(s -> s.hasPermission(2))
                        .executes(ctx -> {
                            ServerPlayer p = ctx.getSource().getPlayerOrException();
                            BlockPos pos = p.blockPosition();
                            Holder<Biome> biomeHolder = p.serverLevel().getBiome(pos);
                            String biomeKey = biomeHolder.unwrapKey().map(k -> k.location().toString()).orElse("unknown");
                            long zoneId = RegionManager.getZoneSeed(pos.getX(), pos.getZ());
                            String microId = RegionManager.getMicroRegionId(zoneId, biomeKey);

                            RegionDataStorage storage = RegionDataStorage.get(p.serverLevel());
                            storage.setRegionData(microId, null, 0);
                            Services.NETWORK.sendSyncPacketToAll(p.getServer(), storage.getAllData(), p.serverLevel().getSeed());
                            
                            ctx.getSource().sendSuccess(() -> Component.literal("Region name cleared."), true);
                            return 1;
                        })));
    }

    public static void tickDebugViz(ServerPlayer player) {
        BlockPos pos = player.blockPosition();
        Holder<Biome> biomeHolder = player.level().getBiome(pos);
        String key = biomeHolder.unwrapKey().map(k->k.location().toString()).orElse("?");

        long zoneId = RegionManager.getZoneSeed(pos.getX(), pos.getZ());
        long worldSeed = player.serverLevel().getSeed();
        long nameSeed = zoneId ^ (key.hashCode() * 31L) ^ worldSeed;

        String name = RegionNameGenerator.generateName(biomeHolder, nameSeed);

        player.displayClientMessage(Component.literal("Region: " + name).withStyle(ChatFormatting.YELLOW), true);
    }
}