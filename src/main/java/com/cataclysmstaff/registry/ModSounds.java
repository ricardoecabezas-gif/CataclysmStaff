package com.cataclysmstaff.registry;

import com.cataclysmstaff.CataclysmStaffMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, CataclysmStaffMod.MODID);

    public static final RegistryObject<SoundEvent> STAFF_CHARGE = register("staff_charge");
    public static final RegistryObject<SoundEvent> BLAST = register("blast");

    private static RegistryObject<SoundEvent> register(String name) {
        return SOUNDS.register(name,
                () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(CataclysmStaffMod.MODID, name)));
    }
}
