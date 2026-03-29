package com.denmoth.rnpoin.events;

import com.denmoth.rnpoin.RNPOIN;
import com.denmoth.rnpoin.commands.RegionDebugCommand;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.village.VillagerTradesEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import com.denmoth.rnpoin.registry.ItemRegistry;
import com.denmoth.rnpoin.world.RegionDataStorage;
import com.denmoth.rnpoin.network.PacketHandler;
import com.denmoth.rnpoin.network.SyncRegionsPacket;
import java.util.List;

@Mod.EventBusSubscriber(modid = RNPOIN.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ModEvents {

    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
            RegionDataStorage storage = RegionDataStorage.get(serverPlayer.serverLevel());
            PacketHandler.INSTANCE.send(PacketDistributor.PLAYER.with(() -> serverPlayer), new SyncRegionsPacket(storage.getAllData(), serverPlayer.serverLevel().getSeed()));
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.side.isServer() && event.phase == TickEvent.Phase.END) {
            if (event.player instanceof ServerPlayer serverPlayer) {
                RegionDebugCommand.tickDebugViz(serverPlayer);
            }
        }
    }

    @SubscribeEvent
    public static void addCustomTrades(VillagerTradesEvent event) {
        if (event.getType() == VillagerProfession.CARTOGRAPHER) {
            // Level 5 (Master) trade
            List<VillagerTrades.ItemListing> trades = event.getTrades().get(5);
            if (trades != null) {
                trades.add((entity, random) -> new net.minecraft.world.item.trading.MerchantOffer(
                        new ItemStack(Items.EMERALD, 23),
                        new ItemStack(Items.COMPASS, 1),
                        new ItemStack(ItemRegistry.REGION_CHARTER.get(), 1),
                        3, // max uses
                        30, // xp reward
                        0.05f // price multiplier
                ));
            }
        }
    }
}