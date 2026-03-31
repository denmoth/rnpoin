package com.denmoth.rnpoin.events;

import com.denmoth.rnpoin.RNPOIN;
import com.denmoth.rnpoin.client.RegionHudOverlay;
import com.denmoth.rnpoin.world.RegionManager;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import com.denmoth.rnpoin.client.RegionPositionScreen;

public class ClientModEvents {

    @Mod.EventBusSubscriber(modid = RNPOIN.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ClientSetup {

        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event) {
            ModLoadingContext.get().registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class, 
                () -> new ConfigScreenHandler.ConfigScreenFactory((mc, screen) -> new RegionPositionScreen(screen)));
        }

        @SubscribeEvent
        public static void registerOverlays(RegisterGuiOverlaysEvent event) {
            event.registerAboveAll("region_name", (gui, guiGraphics, partialTick, screenWidth, screenHeight) -> {
                RegionHudOverlay.INSTANCE.render(guiGraphics, partialTick, screenWidth, screenHeight);
            });
        }

        @SubscribeEvent
        public static void onRegisterKeys(RegisterKeyMappingsEvent event) {
            // Keys registration removed
        }
    }

    @Mod.EventBusSubscriber(modid = RNPOIN.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
    public static class ClientRuntime {

        @SubscribeEvent
        public static void onRegisterClientCommands(RegisterClientCommandsEvent event) {
            event.getDispatcher().register(
                net.minecraft.commands.Commands.literal("rnpoin_hud").executes(context -> {
                    Minecraft.getInstance().tell(() -> {
                        Minecraft.getInstance().setScreen(new RegionPositionScreen(null));
                    });
                    return 1;
                })
            );
        }

        @SubscribeEvent
        public static void onKeyInput(InputEvent.Key event) {
            // Key input logic removed
        }

        @SubscribeEvent
        public static void onClientChat(net.minecraftforge.client.event.ClientChatEvent event) {
            String message = event.getMessage();
            if (message.contains("{region}")) {
                Minecraft mc = Minecraft.getInstance();
                if (mc.player != null) {
                    String regionName = RegionManager.getRegionNameForPlayer(mc.player);
                    event.setMessage(message.replace("{region}", regionName));
                }
            }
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