package com.denmoth.rnpoin;

import com.denmoth.rnpoin.commands.RegionDebugCommand;
import com.denmoth.rnpoin.item.RegionCharterItem;
import com.denmoth.rnpoin.platform.FabricNetworkHelper;
import com.denmoth.rnpoin.platform.Services;
import com.denmoth.rnpoin.world.CustomRegionData;
import com.denmoth.rnpoin.world.RegionDataStorage;
import com.denmoth.rnpoin.world.RegionManager;
import com.denmoth.rnpoin.config.NameConfig;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.object.builder.v1.trade.TradeOfferHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.biome.Biome;

public class RNPOINFabric implements ModInitializer {

    public static final String MOD_ID = "rnpoin";

    public static final Item REGION_CHARTER = new RegionCharterItem(new Item.Properties().stacksTo(1));

    @Override
    public void onInitialize() {
        Registry.register(BuiltInRegistries.ITEM, new ResourceLocation(MOD_ID, "region_charter"), REGION_CHARTER);

        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(content -> {
            content.accept(REGION_CHARTER);
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            RegionDebugCommand.register(dispatcher);
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                RegionDebugCommand.tickDebugViz(player);
            }
        });

        TradeOfferHelper.registerVillagerOffers(VillagerProfession.CARTOGRAPHER, 5, factories -> {
            factories.add((entity, random) -> new MerchantOffer(
                    new ItemStack(Items.EMERALD, 23),
                    new ItemStack(Items.COMPASS, 1),
                    new ItemStack(REGION_CHARTER, 1),
                    3,
                    30,
                    0.05f
            ));
        });

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            RegionDataStorage storage = RegionDataStorage.get(handler.getPlayer().serverLevel());
            Services.NETWORK.sendSyncPacketToPlayer(handler.getPlayer(), storage.getAllData(), handler.getPlayer().serverLevel().getSeed());
        });

        ServerPlayNetworking.registerGlobalReceiver(FabricNetworkHelper.RENAME_PACKET, (server, player, handler, buf, responseSender) -> {
            String newName = buf.readUtf();
            boolean isAdmin = buf.readBoolean();
            
            server.execute(() -> {
                BlockPos pos = player.blockPosition();
                Holder<Biome> biomeHolder = player.serverLevel().getBiome(pos);
                String biomeKey = biomeHolder.unwrapKey().map(k -> k.location().toString()).orElse("unknown");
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
                    
                    ItemStack handItem = player.getMainHandItem();
                    if (handItem.getItem() == REGION_CHARTER) {
                        handItem.shrink(1);
                    } else {
                        handItem = player.getOffhandItem();
                        if (handItem.getItem() == REGION_CHARTER) {
                            handItem.shrink(1);
                        } else {
                            return;
                        }
                    }
                }
                
                storage.setRegionData(microId, newName, renames + 1);
                Services.NETWORK.sendSyncPacketToAll(server, storage.getAllData(), player.serverLevel().getSeed());
            });
        });
    }
}