package com.denmoth.rnpoin.platform;

import com.denmoth.rnpoin.network.PacketHandler;
import com.denmoth.rnpoin.network.RenameRegionPacket;
import com.denmoth.rnpoin.network.SyncRegionsPacket;
import com.denmoth.rnpoin.platform.services.INetworkHelper;
import com.denmoth.rnpoin.world.CustomRegionData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.PacketDistributor;

import java.util.Map;

public class NeoForgeNetworkHelper implements INetworkHelper {

    @Override
    public void sendRenamePacketToServer(String newName, boolean isAdmin) {
        PacketHandler.INSTANCE.sendToServer(new RenameRegionPacket(newName, isAdmin));
    }

    @Override
    public void sendSyncPacketToPlayer(ServerPlayer player, Map<String, CustomRegionData> regions, long seed) {
        PacketHandler.INSTANCE.send(PacketDistributor.PLAYER.with(() -> player), new SyncRegionsPacket(regions, seed));
    }

    @Override
    public void sendSyncPacketToAll(net.minecraft.server.MinecraftServer server, Map<String, CustomRegionData> regions, long seed) {
        PacketHandler.INSTANCE.send(PacketDistributor.ALL.noArg(), new SyncRegionsPacket(regions, seed));
    }
}