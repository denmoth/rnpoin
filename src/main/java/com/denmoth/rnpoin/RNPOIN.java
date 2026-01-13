package com.denmoth.rnpoin;

import com.denmoth.rnpoin.commands.RegionDebugCommand;
import com.mojang.logging.LogUtils;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;

@Mod(RNPOIN.MOD_ID)
public class RNPOIN {
    public static final String MOD_ID = "rnpoin";
    public static final Logger LOGGER = LogUtils.getLogger();

    public RNPOIN() {
        MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onRegisterCommands(RegisterCommandsEvent event) {
        RegionDebugCommand.register(event.getDispatcher());
    }
}