package com.ultimateescape.registry;

import com.ultimateescape.NextbotUltimateEscape;
import com.ultimateescape.entity.NextbotEntity;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = NextbotUltimateEscape.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ModAttributes {
    @SubscribeEvent
    public static void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(ModEntities.NEXTBOT.get(), NextbotEntity.createAttributes().build());
    }
    private ModAttributes() {}
}
