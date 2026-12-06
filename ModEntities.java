package com.ultimateescape.registry;

import com.ultimateescape.NextbotUltimateEscape;
import com.ultimateescape.entity.NextbotEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, NextbotUltimateEscape.MOD_ID);

    public static final RegistryObject<EntityType<NextbotEntity>> NEXTBOT = ENTITY_TYPES.register("nextbot",
            () -> EntityType.Builder.of(NextbotEntity::new, MobCategory.MONSTER)
                    .sized(0.85F, 2.0F).clientTrackingRange(64).updateInterval(1).build("nextbot"));

    private ModEntities() {}
}
