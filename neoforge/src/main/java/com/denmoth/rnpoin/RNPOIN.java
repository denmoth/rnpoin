package com.denmoth.rnpoin;

import com.denmoth.rnpoin.commands.RegionDebugCommand;
import com.denmoth.rnpoin.item.RegionCharterItem;
import com.denmoth.rnpoin.network.PacketHandler;
import com.mojang.logging.LogUtils;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.slf4j.Logger;

@Mod(RNPOIN.MOD_ID)
public class RNPOIN {
    public static final String MOD_ID = "rnpoin";
    public static final Logger LOGGER = LogUtils.getLogger();

    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MOD_ID);
    public static final RegistryObject<Item> REGION_CHARTER = ITEMS.register("region_charter", 
            () -> new RegionCharterItem(new Item.Properties().stacksTo(1)));

    public RNPOIN() {
        IEventBus modEventBus = MinecraftForge.EVENT_BUS;
        IEventBus forgeEventBus = net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext.get().getModEventBus();

        ITEMS.register(forgeEventBus);

        MinecraftForge.EVENT_BUS.register(this);
        
        forgeEventBus.addListener(this::setup);
        forgeEventBus.addListener(this::addCreative);
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(REGION_CHARTER);
        }
    }

    private void setup(final net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            PacketHandler.register();
        });
    }

    @SubscribeEvent
    public void onRegisterCommands(RegisterCommandsEvent event) {
        RegionDebugCommand.register(event.getDispatcher());
    }
}