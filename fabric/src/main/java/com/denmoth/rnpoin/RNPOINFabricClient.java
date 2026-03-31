package com.denmoth.rnpoin;

import com.denmoth.rnpoin.client.ClientRegionData;
import com.denmoth.rnpoin.client.RegionHudOverlay;
import com.denmoth.rnpoin.client.RegionPositionScreen;
import com.denmoth.rnpoin.platform.FabricNetworkHelper;
import com.denmoth.rnpoin.world.CustomRegionData;
import com.denmoth.rnpoin.world.RegionManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.minecraft.client.Minecraft;

import java.util.HashMap;
import java.util.Map;

public class RNPOINFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientSendMessageEvents.MODIFY_CHAT.register(message -> {
            if (message.contains("{region}")) {
                Minecraft mc = Minecraft.getInstance();
                if (mc.player != null) {
                    String regionName = RegionManager.getRegionNameForPlayer(mc.player);
                    return message.replace("{region}", regionName);
                }
            }
            return message;
        });

        HudRenderCallback.EVENT.register((guiGraphics, tickDelta) -> {
            RegionHudOverlay.INSTANCE.render(guiGraphics, tickDelta, Minecraft.getInstance().getWindow().getGuiScaledWidth(), Minecraft.getInstance().getWindow().getGuiScaledHeight());
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player != null && !client.isPaused()) {
                if (client.level.getGameTime() % 10 == 0) {
                    RegionManager.tick(client.player);
                }
            }
        });

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            dispatcher.register(ClientCommandManager.literal("rnpoin_hud").executes(context -> {
                Minecraft.getInstance().tell(() -> {
                    Minecraft.getInstance().setScreen(new RegionPositionScreen(null));
                });
                return 1;
            }));
        });

        ClientPlayNetworking.registerGlobalReceiver(FabricNetworkHelper.SYNC_PACKET, (client, handler, buf, responseSender) -> {
            long worldSeed = buf.readLong();
            Map<String, CustomRegionData> regions = new HashMap<>();
            int size = buf.readInt();
            for (int i = 0; i < size; i++) {
                String id = buf.readUtf();
                String name = buf.readUtf();
                int count = buf.readInt();
                regions.put(id, new CustomRegionData(name, count));
            }

            client.execute(() -> {
                ClientRegionData.updateRegions(regions, worldSeed);
            });
        });
    }
}