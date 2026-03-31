package com.denmoth.rnpoin.platform;

import com.denmoth.rnpoin.platform.services.INetworkHelper;
import com.denmoth.rnpoin.world.CustomRegionData;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.MinecraftServer;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;

import java.util.Map;

public class FabricNetworkHelper implements INetworkHelper {

    public static final ResourceLocation SYNC_PACKET = new ResourceLocation("rnpoin", "sync_regions");
    public static final ResourceLocation RENAME_PACKET = new ResourceLocation("rnpoin", "rename_region");

    @Override
    public void sendRenamePacketToServer(String newName, boolean isAdmin) {
        FriendlyByteBuf buf = PacketByteBufs.create();
        buf.writeUtf(newName);
        buf.writeBoolean(isAdmin);
        ClientPlayNetworking.send(RENAME_PACKET, buf);
    }

    @Override
    public void sendSyncPacketToPlayer(ServerPlayer player, Map<String, CustomRegionData> regions, long seed) {
        FriendlyByteBuf buf = PacketByteBufs.create();
        buf.writeLong(seed);
        buf.writeInt(regions.size());
        for (Map.Entry<String, CustomRegionData> entry : regions.entrySet()) {
            buf.writeUtf(entry.getKey());
            buf.writeUtf(entry.getValue().customName);
            buf.writeInt(entry.getValue().renameCount);
        }
        ServerPlayNetworking.send(player, SYNC_PACKET, buf);
    }

    @Override
    public void sendSyncPacketToAll(MinecraftServer server, Map<String, CustomRegionData> regions, long seed) {
        FriendlyByteBuf buf = PacketByteBufs.create();
        buf.writeLong(seed);
        buf.writeInt(regions.size());
        for (Map.Entry<String, CustomRegionData> entry : regions.entrySet()) {
            buf.writeUtf(entry.getKey());
            buf.writeUtf(entry.getValue().customName);
            buf.writeInt(entry.getValue().renameCount);
        }
        
        for (ServerPlayer player : PlayerLookup.all(server)) {
            ServerPlayNetworking.send(player, SYNC_PACKET, buf);
        }
    }
}