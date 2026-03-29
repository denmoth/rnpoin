package com.denmoth.rnpoin.registry;

import com.denmoth.rnpoin.RNPOIN;
import com.denmoth.rnpoin.item.RegionCharterItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ItemRegistry {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, RNPOIN.MOD_ID);

    public static final RegistryObject<Item> REGION_CHARTER = ITEMS.register("region_charter", 
            () -> new RegionCharterItem(new Item.Properties().stacksTo(1)));

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}