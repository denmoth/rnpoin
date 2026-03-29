package com.denmoth.rnpoin.network;

import com.denmoth.rnpoin.RNPOIN;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public class PacketHandler {
    private static final String PROTOCOL_VERSION = "1";
    public static final SimpleChannel INSTANCE = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(RNPOIN.MOD_ID, "main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals
    );

    private static int id = 0;

    public static void register() {
        INSTANCE.registerMessage(id++, SyncRegionsPacket.class, SyncRegionsPacket::encode, SyncRegionsPacket::new, SyncRegionsPacket::handle);
        INSTANCE.registerMessage(id++, RenameRegionPacket.class, RenameRegionPacket::encode, RenameRegionPacket::new, RenameRegionPacket::handle);
    }
}