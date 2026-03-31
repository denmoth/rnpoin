package com.denmoth.rnpoin.network;

import com.denmoth.rnpoin.config.NameConfig;
import com.denmoth.rnpoin.world.CustomRegionData;
import com.denmoth.rnpoin.world.RegionDataStorage;
import com.denmoth.rnpoin.world.RegionManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.biome.Biome;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;

import java.util.function.Supplier;

public class RenameRegionPacket {
    private final String newName;
    private final boolean isAdmin;

    public RenameRegionPacket(String newName, boolean isAdmin) {
        this.newName = newName;
        this.isAdmin = isAdmin;
    }

    public RenameRegionPacket(FriendlyByteBuf buf) {
        this.newName = buf.readUtf();
        this.isAdmin = buf.readBoolean();
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeUtf(newName);
        buf.writeBoolean(isAdmin);
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer player = ctx.get().getSender();
            if (player != null) {
                BlockPos pos = player.blockPosition();
                Holder<Biome> biomeHolder = player.serverLevel().getBiome(pos);
                String biomeKey = biomeHolder.unwrapKey()
                        .map(k -> k.location().toString()).orElse("unknown");
                long zoneId = RegionManager.getZoneSeed(pos.getX(), pos.getZ());
                String microId = RegionManager.getMicroRegionId(zoneId, biomeKey);
                RegionDataStorage storage = RegionDataStorage.get(player.serverLevel());

                CustomRegionData currentData = storage.getRegionData(microId);
                int limit = NameConfig.data != null ? NameConfig.data.max_renames_per_region : -1;

                int renames = currentData == null ? 0 : currentData.renameCount;

                if (!isAdmin) {
                    if (limit != -1 && renames >= limit) {
                        player.displayClientMessage(Component.translatable("rnpoin.message.rename_limit_reached"), true);
                        return;
                    }

                    // Consume item
                    net.minecraft.world.item.ItemStack handItem = player.getMainHandItem();
                    if (handItem.getItem() == com.denmoth.rnpoin.RNPOIN.REGION_CHARTER.get()) {
                        handItem.shrink(1);
                    } else {
                        // try offhand
                        handItem = player.getOffhandItem();
                        if (handItem.getItem() == com.denmoth.rnpoin.RNPOIN.REGION_CHARTER.get()) {
                            handItem.shrink(1);
                        } else {
                            // No item found, illegal packet?
                            return;
                        }
                    }
                }

                storage.setRegionData(microId, newName, renames + 1);
                
                // Sync to all players
                PacketHandler.INSTANCE.send(PacketDistributor.ALL.noArg(), new SyncRegionsPacket(storage.getAllData(), player.serverLevel().getSeed()));
            }
        });
        ctx.get().setPacketHandled(true);
    }
}