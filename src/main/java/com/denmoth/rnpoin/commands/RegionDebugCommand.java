package com.denmoth.rnpoin.commands;

import com.denmoth.rnpoin.world.RegionManager;
import com.denmoth.rnpoin.world.RegionNameGenerator;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.denmoth.rnpoin.world.RegionDataStorage;
import com.denmoth.rnpoin.network.PacketHandler;
import com.denmoth.rnpoin.network.SyncRegionsPacket;
import net.minecraftforge.network.PacketDistributor;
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
                                    long zoneId = RegionManager.getZoneSeed(p.getBlockX(), p.getBlockZ());
                                    
                                    RegionDataStorage storage = RegionDataStorage.get(p.serverLevel());
                                    storage.setRegionData(zoneId, newName, 0); // Admins reset the counter
                                    PacketHandler.INSTANCE.send(PacketDistributor.ALL.noArg(), new SyncRegionsPacket(storage.getAllData(), p.serverLevel().getSeed()));
                                    
                                    ctx.getSource().sendSuccess(() -> Component.literal("Region renamed to: " + newName), true);
                                    return 1;
                                })))
                .then(Commands.literal("clear_name")
                        .requires(s -> s.hasPermission(2))
                        .executes(ctx -> {
                            ServerPlayer p = ctx.getSource().getPlayerOrException();
                            long zoneId = RegionManager.getZoneSeed(p.getBlockX(), p.getBlockZ());
                            
                            RegionDataStorage storage = RegionDataStorage.get(p.serverLevel());
                            storage.setRegionData(zoneId, null, 0);
                            PacketHandler.INSTANCE.send(PacketDistributor.ALL.noArg(), new SyncRegionsPacket(storage.getAllData(), p.serverLevel().getSeed()));
                            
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