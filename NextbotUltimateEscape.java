package com.ultimateescape;

import com.ultimateescape.network.MovementNetwork;
import com.ultimateescape.profile.NextbotProfiles;
import com.mojang.logging.LogUtils;
import org.slf4j.Logger;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.common.MinecraftForge;
import com.ultimateescape.registry.ModEntities;
import com.ultimateescape.registry.ModItems;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(NextbotUltimateEscape.MOD_ID)
public final class NextbotUltimateEscape {
    public static final String MOD_ID = "ultimateescape";
    public static final Logger LOGGER = LogUtils.getLogger();

    public NextbotUltimateEscape() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ModEntities.ENTITY_TYPES.register(bus);
        ModItems.ITEMS.register(bus);
        MovementNetwork.register();
        MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) { NextbotProfiles.load(); }
}
