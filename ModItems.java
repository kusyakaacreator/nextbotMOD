package com.ultimateescape.registry;

import com.ultimateescape.NextbotUltimateEscape;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, NextbotUltimateEscape.MOD_ID);
    public static final RegistryObject<Item> NEXTBOT_SPAWN_EGG = ITEMS.register("nextbot_spawn_egg",
            () -> new SpawnEggItem(ModEntities.NEXTBOT, 0x202020, 0xE83B3B, new Item.Properties()));
    private ModItems() {}
}
