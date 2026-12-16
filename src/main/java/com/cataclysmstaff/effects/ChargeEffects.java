package com.cataclysmstaff.effects;

import com.cataclysmstaff.CataclysmStaffItem;
import net.minecraft.core.particles.DustColorTransitionOptions;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/** Particulas mientras se carga el baculo. Solo usa Level#addParticle, asi que es seguro en ambos lados. */
public final class ChargeEffects {
    private static final DustParticleOptions BLUE =
            new DustParticleOptions(new Vector3f(0.25F, 0.65F, 1.0F), 1.3F);
    private static final DustColorTransitionOptions CORE =
            new DustColorTransitionOptions(new Vector3f(1.0F, 1.0F, 1.0F), new Vector3f(0.15F, 0.45F, 1.0F), 1.6F);

    private ChargeEffects() {
    }

    public static void spawn(Level level, LivingEntity entity, int elapsed) {
        float f = Mth.clamp(elapsed / (float) CataclysmStaffItem.CHARGE_TICKS, 0.0F, 1.0F);
        boolean full = elapsed >= CataclysmStaffItem.CHARGE_TICKS;
        RandomSource r = level.random;

        double px = entity.getX();
        double py = entity.getY();
        double pz = entity.getZ();
        double cy = py + entity.getBbHeight() * 0.5D;

        // 1) Glifos magicos que convergen hacia el cuerpo
        int glyphs = 1 + (int) (f * 4.0F);
        for (int i = 0; i < glyphs; i++) {
            Vec3 dir = randomDirection(r).scale(2.0D + r.nextDouble() * 1.6D);
            level.addParticle(ParticleTypes.ENCHANT, px, cy + 0.4D, pz, dir.x, dir.y, dir.z);
        }

        // 2) Dos anillos de energia girando en el suelo
        int segs = 3 + (int) (f * 7.0F);
        double spin = elapsed * 0.35D;
        double ringR = 1.2D + 0.7D * f;
        for (int i = 0; i < segs; i++) {
            double a = spin + i * (Math.PI * 2.0D / segs);
            level.addParticle(ParticleTypes.SOUL_FIRE_FLAME,
                    px + Math.cos(a) * ringR, py + 0.05D, pz + Math.sin(a) * ringR,
                    0.0D, 0.03D + 0.07D * f, 0.0D);
            double b = -spin * 1.3D + i * (Math.PI * 2.0D / segs);
            level.addParticle(BLUE,
                    px + Math.cos(b) * (ringR + 0.7D), py + 0.08D, pz + Math.sin(b) * (ringR + 0.7D),
                    0.0D, 0.02D + 0.05D * f, 0.0D);
        }

        // 3) Columnas de luz que suben cuando la carga pasa del 30%
        if (f > 0.3F) {
            int cols = (int) (f * 6.0F);
            for (int i = 0; i < cols; i++) {
                double a = r.nextDouble() * Math.PI * 2.0D;
                double rr = 0.5D + r.nextDouble() * 0.9D;
                level.addParticle(BLUE, px + Math.cos(a) * rr, py + 0.1D, pz + Math.sin(a) * rr,
                        0.0D, 0.15D + 0.25D * f, 0.0D);
            }
        }

        // 4) Chispas electricas cada pocos ticks
        if (elapsed % 4 == 0) {
            int sparks = 3 + (int) (f * 10.0F);
            for (int i = 0; i < sparks; i++) {
                Vec3 d = randomDirection(r);
                level.addParticle(ParticleTypes.ELECTRIC_SPARK,
                        px + d.x * 1.2D, cy + d.y * 1.2D, pz + d.z * 1.2D,
                        d.x * 0.25D, d.y * 0.25D, d.z * 0.25D);
            }
        }

        // 5) Brillo del orbe, cerca del baculo
        Vec3 look = entity.getLookAngle();
        Vec3 right = look.cross(new Vec3(0.0D, 1.0D, 0.0D)).normalize();
        Vec3 orb = entity.getEyePosition().add(look.scale(1.0D)).add(right.scale(0.4D)).add(0.0D, -0.25D, 0.0D);
        level.addParticle(CORE, orb.x + r.nextGaussian() * 0.06D, orb.y + r.nextGaussian() * 0.06D,
                orb.z + r.nextGaussian() * 0.06D, 0.0D, 0.0D, 0.0D);

        // 6) Carga completa: aura potente y rafaga al llegar
        if (full) {
            for (int i = 0; i < 4; i++) {
                double a = r.nextDouble() * Math.PI * 2.0D;
                double rr = 0.4D + r.nextDouble() * 1.2D;
                level.addParticle(ParticleTypes.END_ROD, px + Math.cos(a) * rr, py + 0.1D, pz + Math.sin(a) * rr,
                        0.0D, 0.25D + r.nextDouble() * 0.35D, 0.0D);
            }
            if (elapsed == CataclysmStaffItem.CHARGE_TICKS) {
                for (int i = 0; i < 40; i++) {
                    Vec3 d = randomDirection(r);
                    level.addParticle(ParticleTypes.END_ROD, px, cy, pz, d.x * 0.5D, d.y * 0.5D, d.z * 0.5D);
                }
            }
        }
    }

    private static Vec3 randomDirection(RandomSource r) {
        Vec3 v = new Vec3(r.nextGaussian(), r.nextGaussian(), r.nextGaussian());
        return v.lengthSqr() < 1.0E-6D ? new Vec3(0.0D, 1.0D, 0.0D) : v.normalize();
    }
}
