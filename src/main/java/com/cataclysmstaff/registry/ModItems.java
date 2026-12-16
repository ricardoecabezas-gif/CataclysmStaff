package com.cataclysmstaff.registry;

import com.cataclysmstaff.CataclysmStaffMod;
import com.cataclysmstaff.CataclysmStaffItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, CataclysmStaffMod.MODID);

    public static final RegistryObject<Item> CATACLYSM_STAFF = ITEMS.register("cataclysm_staff",
            () -> new CataclysmStaffItem(new Item.Properties().stacksTo(1).fireResistant().rarity(Rarity.EPIC)));
}
