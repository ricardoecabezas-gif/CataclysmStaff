package com.cataclysmstaff.registry;

import com.cataclysmstaff.CataclysmStaffMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, CataclysmStaffMod.MODID);

    public static final RegistryObject<CreativeModeTab> MAIN = TABS.register("main",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup." + CataclysmStaffMod.MODID))
                    .icon(() -> new ItemStack(ModItems.CATACLYSM_STAFF.get()))
                    .displayItems((params, output) -> output.accept(ModItems.CATACLYSM_STAFF.get()))
                    .build());
}
