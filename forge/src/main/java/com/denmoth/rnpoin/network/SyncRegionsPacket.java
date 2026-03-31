package com.denmoth.rnpoin.network;

import com.denmoth.rnpoin.world.CustomRegionData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

public class SyncRegionsPacket {
    private final Map<String, CustomRegionData> regions;
    private final long worldSeed;

    public SyncRegionsPacket(Map<String, CustomRegionData> regions, long worldSeed) {
        this.regions = regions;
        this.worldSeed = worldSeed;
    }

    public SyncRegionsPacket(FriendlyByteBuf buf) {
        this.worldSeed = buf.readLong();
        this.regions = new HashMap<>();
        int size = buf.readInt();
        for (int i = 0; i < size; i++) {
            String id = buf.readUtf();
            String name = buf.readUtf();
            int count = buf.readInt();
            this.regions.put(id, new CustomRegionData(name, count));
        }
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeLong(worldSeed);
        buf.writeInt(regions.size());
        for (Map.Entry<String, CustomRegionData> entry : regions.entrySet()) {
            buf.writeUtf(entry.getKey());
            buf.writeUtf(entry.getValue().customName);
            buf.writeInt(entry.getValue().renameCount);
        }
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            // Client-side handling to store custom regions
            com.denmoth.rnpoin.client.ClientRegionData.updateRegions(regions, worldSeed);
        });
        ctx.get().setPacketHandled(true);
    }
}