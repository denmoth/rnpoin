package com.denmoth.rnpoin;

import com.denmoth.rnpoin.commands.RegionDebugCommand;
import com.mojang.logging.LogUtils;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;

@Mod(RNPOIN.MOD_ID)
public class RNPOIN {
    public static final String MOD_ID = "rnpoin";
    public static final Logger LOGGER = LogUtils.getLogger();

    public RNPOIN() {
        IEventBus modEventBus = MinecraftForge.EVENT_BUS;
        IEventBus forgeEventBus = net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext.get().getModEventBus();

        com.denmoth.rnpoin.registry.ItemRegistry.register(forgeEventBus);

        MinecraftForge.EVENT_BUS.register(this);
        
        forgeEventBus.addListener(this::setup);
        forgeEventBus.addListener(this::addCreative);
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(com.denmoth.rnpoin.registry.ItemRegistry.REGION_CHARTER);
        }
    }

    private void setup(final net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            com.denmoth.rnpoin.network.PacketHandler.register();
        });
    }

    @SubscribeEvent
    public void onRegisterCommands(RegisterCommandsEvent event) {
        RegionDebugCommand.register(event.getDispatcher());
    }
}