package com.cataclysmstaff;

import net.minecraftforge.common.ForgeConfigSpec;

public class StaffConfig {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.IntValue BLAST_RADIUS;
    public static final ForgeConfigSpec.BooleanValue DESTROY_BLOCKS;
    public static final ForgeConfigSpec.DoubleValue DAMAGE;
    public static final ForgeConfigSpec.IntValue COOLDOWN_TICKS;
    public static final ForgeConfigSpec.BooleanValue CENTER_ON_PLAYER;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        b.push("staff");
        BLAST_RADIUS = b.comment("Radio de la explosion en bloques con la carga completa (25 = 50x50 bloques de diametro)")
                .defineInRange("blastRadius", 25, 5, 50);
        DESTROY_BLOCKS = b.comment("Si la explosion destruye bloques")
                .define("destroyBlocks", true);
        DAMAGE = b.comment("Dano en el centro de la explosion (baja hacia el borde)")
                .defineInRange("damage", 60.0D, 0.0D, 10000.0D);
        COOLDOWN_TICKS = b.comment("Enfriamiento tras disparar, en ticks (20 ticks = 1 segundo)")
                .defineInRange("cooldownTicks", 200, 0, 72000);
        CENTER_ON_PLAYER = b.comment("true = la explosion sale centrada en el jugador; false = donde apunta la mira")
                .define("centerOnPlayer", false);
        b.pop();
        SPEC = b.build();
    }
}
