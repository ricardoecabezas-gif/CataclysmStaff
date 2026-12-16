package com.cataclysmstaff.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.ParticleStatus;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.DustColorTransitionOptions;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/** Efectos visuales de un cataclismo (solo cliente). */
public class ClientBlast {
    public static final int WAVE_TICKS = 24;
    public static final int LIFETIME = 80;

    private static final DustColorTransitionOptions RING =
            new DustColorTransitionOptions(new Vector3f(1.0F, 1.0F, 1.0F), new Vector3f(0.10F, 0.35F, 1.0F), 2.4F);
    private static final DustColorTransitionOptions CORE =
            new DustColorTransitionOptions(new Vector3f(1.0F, 1.0F, 1.0F), new Vector3f(0.20F, 0.55F, 1.0F), 4.0F);
    private static final DustParticleOptions PILLAR =
            new DustParticleOptions(new Vector3f(0.45F, 0.85F, 1.0F), 3.0F);

    public final Vec3 center;
    public final int radius;
    public int age = 0;

    private final double density;

    public ClientBlast(Vec3 center, int radius) {
        this.center = center;
        this.radius = radius;
        ParticleStatus status = Minecraft.getInstance().options.particles().get();
        this.density = status == ParticleStatus.ALL ? 1.0D : (status == ParticleStatus.DECREASED ? 0.5D : 0.2D);
    }

    public boolean isDone() {
        return age >= LIFETIME;
    }

    private static double easeOut(double t) {
        double inv = 1.0D - t;
        return 1.0D - inv * inv * inv;
    }

    public void tick(ClientLevel level) {
        age++;
        RandomSource r = level.random;
        double wave = radius * easeOut(Math.min(1.0D, age / (double) WAVE_TICKS));

        if (age == 1) {
            initialBurst(level, r);
        }
        if (age <= 40) {
            pillar(level, r);
        }
        if (age <= WAVE_TICKS + 4) {
            rings(level, r, wave);
        }
        if (age <= 30) {
            core(level, r);
        }
        if (age <= WAVE_TICKS) {
            lightning(level, r, wave);
        }
        if (age > 6 && age <= 60) {
            aftermath(level, r);
        }
    }

    private void add(ClientLevel level, ParticleOptions options, double x, double y, double z,
                     double vx, double vy, double vz) {
        if (density < 1.0D && level.random.nextDouble() > density) {
            return;
        }
        Vec3 cam = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        double dx = cam.x - x;
        double dy = cam.y - y;
        double dz = cam.z - z;
        if (dx * dx + dy * dy + dz * dz > 200.0D * 200.0D) {
            return;
        }
        level.addParticle(options, true, x, y, z, vx, vy, vz);
    }

    private void initialBurst(ClientLevel level, RandomSource r) {
        double cx = center.x;
        double cy = center.y;
        double cz = center.z;
        for (int i = 0; i < 10; i++) {
            add(level, ParticleTypes.FLASH, cx + r.nextGaussian() * 2.0D, cy + r.nextGaussian() * 2.0D,
                    cz + r.nextGaussian() * 2.0D, 0.0D, 0.0D, 0.0D);
        }
        for (int i = 0; i < 5; i++) {
            add(level, ParticleTypes.EXPLOSION_EMITTER,
                    cx + (r.nextDouble() - 0.5D) * radius * 0.6D,
                    cy + (r.nextDouble() - 0.3D) * radius * 0.3D,
                    cz + (r.nextDouble() - 0.5D) * radius * 0.6D, 0.0D, 0.0D, 0.0D);
        }
        for (int i = 0; i < 6; i++) {
            add(level, ParticleTypes.SONIC_BOOM, cx + r.nextGaussian() * 1.5D, cy + i * 1.5D,
                    cz + r.nextGaussian() * 1.5D, 0.0D, 0.0D, 0.0D);
        }
    }

    /** Columna de luz hacia el cielo, estilo anime. */
    private void pillar(ClientLevel level, RandomSource r) {
        double fade = 1.0D - age / 40.0D;
        double pr = 0.8D + radius * 0.12D * fade;
        for (int i = 0; i < 40; i++) {
            double a = r.nextDouble() * Math.PI * 2.0D;
            double rr = Math.sqrt(r.nextDouble()) * pr;
            double h = r.nextDouble() * 90.0D;
            ParticleOptions p = (i % 2 == 0) ? PILLAR : ParticleTypes.END_ROD;
            add(level, p, center.x + Math.cos(a) * rr, center.y + h, center.z + Math.sin(a) * rr,
                    0.0D, 0.3D + r.nextDouble() * 0.5D, 0.0D);
        }
    }

    /** Onda de choque: anillo en el suelo + tres circulos verticales (como un giroscopio). */
    private void rings(ClientLevel level, RandomSource r, double wave) {
        if (wave < 0.5D) {
            return;
        }
        int n = (int) Math.min(200, Math.max(24, Math.PI * 2.0D * wave / 1.1D));
        double cx = center.x;
        double cy = center.y;
        double cz = center.z;
        for (int i = 0; i < n; i++) {
            double a = (i + r.nextDouble()) * (Math.PI * 2.0D / n);
            double ox = Math.cos(a);
            double oz = Math.sin(a);

            // Anillo horizontal
            add(level, RING, cx + ox * wave, cy + 0.3D + r.nextDouble() * 1.2D, cz + oz * wave,
                    ox * 0.25D, 0.02D, oz * 0.25D);
            if (i % 3 == 0) {
                add(level, ParticleTypes.CLOUD, cx + ox * wave, cy + 0.5D, cz + oz * wave,
                        ox * 0.35D, 0.08D, oz * 0.35D);
            }
            if (i % 4 == 0) {
                add(level, ParticleTypes.LARGE_SMOKE, cx + ox * wave * 0.9D, cy + 0.3D, cz + oz * wave * 0.9D,
                        ox * 0.1D, 0.12D, oz * 0.1D);
            }

            // Tres circulos verticales (planos distintos)
            if (i % 2 == 0) {
                double s = Math.sin(a);
                double c = Math.cos(a);
                add(level, RING, cx + c * wave, cy + s * wave, cz, c * 0.2D, s * 0.2D, 0.0D);
                add(level, RING, cx, cy + s * wave, cz + c * wave, 0.0D, s * 0.2D, c * 0.2D);
                add(level, ParticleTypes.END_ROD, cx + c * wave * 0.7071D, cy + s * wave,
                        cz + c * wave * 0.7071D, c * 0.1D, s * 0.1D, c * 0.1D);
            }
        }
    }

    /** Nucleo brillante en el centro. */
    private void core(ClientLevel level, RandomSource r) {
        double size = 1.0D + radius * 0.08D * (1.0D - age / 30.0D);
        for (int i = 0; i < 12; i++) {
            add(level, CORE, center.x + r.nextGaussian() * size, center.y + r.nextGaussian() * size,
                    center.z + r.nextGaussian() * size, 0.0D, 0.0D, 0.0D);
        }
    }

    /** Rayos/chispas en el frente de la onda. */
    private void lightning(ClientLevel level, RandomSource r, double wave) {
        for (int i = 0; i < 80; i++) {
            Vec3 d = new Vec3(r.nextGaussian(), r.nextGaussian(), r.nextGaussian());
            d = d.lengthSqr() < 1.0E-6D ? new Vec3(0.0D, 1.0D, 0.0D) : d.normalize();
            add(level, ParticleTypes.ELECTRIC_SPARK,
                    center.x + d.x * wave, center.y + d.y * wave, center.z + d.z * wave,
                    d.x * 0.4D + r.nextGaussian() * 0.1D, d.y * 0.4D + r.nextGaussian() * 0.1D,
                    d.z * 0.4D + r.nextGaussian() * 0.1D);
        }
    }

    /** Motas de luz y humo que quedan flotando despues. */
    private void aftermath(ClientLevel level, RandomSource r) {
        for (int i = 0; i < 14; i++) {
            double dist = Math.cbrt(r.nextDouble()) * radius * 0.9D;
            Vec3 d = new Vec3(r.nextGaussian(), r.nextGaussian(), r.nextGaussian());
            d = d.lengthSqr() < 1.0E-6D ? new Vec3(0.0D, 1.0D, 0.0D) : d.normalize();
            ParticleOptions p = (i % 2 == 0) ? ParticleTypes.END_ROD : ParticleTypes.SOUL_FIRE_FLAME;
            add(level, p, center.x + d.x * dist, center.y + d.y * dist, center.z + d.z * dist,
                    0.0D, 0.05D + r.nextDouble() * 0.1D, 0.0D);
        }
        for (int i = 0; i < 6; i++) {
            double a = r.nextDouble() * Math.PI * 2.0D;
            double rr = (0.2D + r.nextDouble() * 0.7D) * radius;
            add(level, ParticleTypes.CAMPFIRE_COSY_SMOKE, center.x + Math.cos(a) * rr, center.y,
                    center.z + Math.sin(a) * rr, 0.0D, 0.12D, 0.0D);
        }
    }

    /** Intensidad del temblor de camara (en grados). */
    public float shake(Vec3 cameraPos, float partial) {
        double dist = cameraPos.distanceTo(center);
        float fade = Math.max(0.0F, 1.0F - (age + partial) / 60.0F);
        float distFactor = (float) Mth.clamp(1.0D - dist / (radius * 4.0D + 16.0D), 0.0D, 1.0D);
        return fade * fade * distFactor * 3.0F;
    }

    /** Opacidad del destello blanco de pantalla (0..1). */
    public float flash(Vec3 eyePos, float partial) {
        float t = (age + partial) / 16.0F;
        if (t >= 1.0F) {
            return 0.0F;
        }
        double dist = eyePos.distanceTo(center);
        float distFactor = (float) Mth.clamp(1.0D - dist / (radius * 2.5D + 10.0D), 0.0D, 1.0D);
        float f = 1.0F - t;
        return f * f * distFactor;
    }
}
