package com.denmoth.rnpoin.platform.services;

import net.minecraft.server.level.ServerPlayer;

public interface INetworkHelper {
    void sendRenamePacketToServer(String newName, boolean isAdmin);
    void sendSyncPacketToPlayer(ServerPlayer player, java.util.Map<String, com.denmoth.rnpoin.world.CustomRegionData> regions, long seed);
    void sendSyncPacketToAll(net.minecraft.server.MinecraftServer server, java.util.Map<String, com.denmoth.rnpoin.world.CustomRegionData> regions, long seed);
}