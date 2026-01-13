package com.denmoth.rnpoin.events;

import com.denmoth.rnpoin.RNPOIN;
import com.denmoth.rnpoin.client.RegionHudOverlay;
import com.denmoth.rnpoin.world.RegionManager;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

public class ClientModEvents {

    @Mod.EventBusSubscriber(modid = RNPOIN.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ClientSetup {

        @SubscribeEvent
        public static void registerOverlays(RegisterGuiOverlaysEvent event) {
            event.registerAboveAll("region_name", RegionHudOverlay.INSTANCE);
        }

        @SubscribeEvent
        public static void onRegisterKeys(RegisterKeyMappingsEvent event) {
            // Keys registration removed
        }
    }

    @Mod.EventBusSubscriber(modid = RNPOIN.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
    public static class ClientRuntime {

        @SubscribeEvent
        public static void onKeyInput(InputEvent.Key event) {
            // Key input logic removed
        }

        @SubscribeEvent
        public static void onClientTick(TickEvent.ClientTickEvent event) {
            if (event.phase == TickEvent.Phase.END) {
                Minecraft mc = Minecraft.getInstance();
                if (mc.player != null && !mc.isPaused()) {
                    if (mc.level.getGameTime() % 10 == 0) {
                        RegionManager.tick(mc.player);
                    }
                }
            }
        }
    }
}