package com.cataclysmstaff.server;

import com.cataclysmstaff.CataclysmStaffMod;
import com.cataclysmstaff.StaffConfig;
import com.cataclysmstaff.network.BlastPacket;
import com.cataclysmstaff.network.ModNetwork;
import com.cataclysmstaff.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Gestiona los cataclismos activos en el servidor. La onda se expande durante WAVE_TICKS ticks
 * destruyendo bloques de dentro hacia fuera (con un limite de bloques por tick para no congelar el servidor).
 */
@Mod.EventBusSubscriber(modid = CataclysmStaffMod.MODID)
public class BlastManager {
    public static final int WAVE_TICKS = 24;
    private static final int MAX_CHANGES_PER_TICK = 7000;
    private static final List<Blast> BLASTS = new ArrayList<>();

    public static void start(ServerLevel level, Vec3 center, int radius, LivingEntity owner) {
        BLASTS.add(new Blast(level, center, radius, owner == null ? null : owner.getUUID()));

        if (owner != null) {
            // Para que el lanzador no muera al caer al crater que acaba de abrir
            owner.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 200, 0, false, false, false));
        }

        // VFX: se genera en el cliente de todos los jugadores cercanos
        ModNetwork.CHANNEL.send(
                PacketDistributor.NEAR.with(() -> new PacketDistributor.TargetPoint(
                        center.x, center.y, center.z, 512.0D, level.dimension())),
                new BlastPacket(center.x, center.y, center.z, radius));
    }

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel serverLevel)) {
            return;
        }
        Iterator<Blast> it = BLASTS.iterator();
        while (it.hasNext()) {
            Blast blast = it.next();
            if (blast.level != serverLevel) {
                continue;
            }
            if (blast.tick()) {
                it.remove();
            }
        }
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        BLASTS.clear();
    }

    private static double easeOut(double t) {
        double inv = 1.0D - t;
        return 1.0D - inv * inv * inv;
    }

    private static final class Blast {
        final ServerLevel level;
        final Vec3 center;
        final int radius;
        final UUID owner;
        final long[] offsets;
        final Set<UUID> hit = new HashSet<>();
        int cursor = 0;
        int age = 0;

        Blast(ServerLevel level, Vec3 center, int radius, UUID owner) {
            this.level = level;
            this.center = center;
            this.radius = radius;
            this.owner = owner;
            this.offsets = buildOffsets(radius);
        }

        /** Todas las posiciones de la esfera, ordenadas de dentro hacia fuera. */
        private static long[] buildOffsets(int r) {
            int side = r * 2 + 1;
            long[] tmp = new long[side * side * side];
            int n = 0;
            int r2 = r * r;
            for (int dx = -r; dx <= r; dx++) {
                for (int dy = -r; dy <= r; dy++) {
                    for (int dz = -r; dz <= r; dz++) {
                        int d2 = dx * dx + dy * dy + dz * dz;
                        if (d2 <= r2) {
                            tmp[n++] = ((long) d2 << 21)
                                    | ((long) (dx + 64) << 14)
                                    | ((long) (dy + 64) << 7)
                                    | (long) (dz + 64);
                        }
                    }
                }
            }
            long[] result = Arrays.copyOf(tmp, n);
            Arrays.sort(result);
            return result;
        }

        /** @return true cuando ya termino */
        boolean tick() {
            age++;
            double wave = radius * easeOut(Math.min(1.0D, age / (double) WAVE_TICKS));

            playLayeredSounds();
            hurtEntities(wave);
            if (StaffConfig.DESTROY_BLOCKS.get()) {
                destroyBlocks(wave * wave);
            }

            Entity caster = owner == null ? null : level.getEntity(owner);
            if (caster != null) {
                caster.fallDistance = 0.0F;
            }

            boolean blocksDone = !StaffConfig.DESTROY_BLOCKS.get() || cursor >= offsets.length;
            return (age >= WAVE_TICKS && blocksDone) || age > 600;
        }

        private void playLayeredSounds() {
            double x = center.x;
            double y = center.y;
            double z = center.z;
            if (age == 1) {
                level.playSound(null, x, y, z, ModSounds.BLAST.get(), SoundSource.PLAYERS, 12.0F, 1.0F);
                level.playSound(null, x, y, z, SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 10.0F, 0.5F);
                level.playSound(null, x, y, z, SoundEvents.WARDEN_SONIC_BOOM, SoundSource.PLAYERS, 10.0F, 0.6F);
            } else if (age == 8) {
                level.playSound(null, x, y, z, SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.PLAYERS, 12.0F, 0.5F);
            } else if (age == 16) {
                level.playSound(null, x, y, z, SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 10.0F, 0.35F);
                level.playSound(null, x, y, z, SoundEvents.DRAGON_FIREBALL_EXPLODE, SoundSource.PLAYERS, 8.0F, 0.5F);
            }
        }

        private void hurtEntities(double wave) {
            AABB box = new AABB(center.x - wave, center.y - wave, center.z - wave,
                    center.x + wave, center.y + wave, center.z + wave);
            Entity ownerEntity = owner == null ? null : level.getEntity(owner);
            DamageSource source = level.damageSources().explosion(ownerEntity, ownerEntity);

            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, box)) {
                if (e.getUUID().equals(owner) || hit.contains(e.getUUID())) {
                    continue;
                }
                double dist = e.position().distanceTo(center);
                if (dist > wave) {
                    continue;
                }
                hit.add(e.getUUID());

                float damage = (float) (StaffConfig.DAMAGE.get() * (1.0D - 0.6D * dist / Math.max(1, radius)));
                e.hurt(source, damage);

                Vec3 dir = new Vec3(e.getX() - center.x, 0.0D, e.getZ() - center.z);
                dir = dir.lengthSqr() < 1.0E-4D ? new Vec3(0.0D, 0.0D, 1.0D) : dir.normalize();
                double kb = 2.5D * (1.0D - 0.7D * dist / Math.max(1, radius));
                e.setDeltaMovement(e.getDeltaMovement().add(dir.x * kb, 0.9D, dir.z * kb));
                e.hurtMarked = true;
            }
        }

        private void destroyBlocks(double wave2) {
            BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
            int bx = Mth.floor(center.x);
            int by = Mth.floor(center.y);
            int bz = Mth.floor(center.z);
            int minY = level.getMinBuildHeight();
            int maxY = level.getMaxBuildHeight();
            int changed = 0;

            while (cursor < offsets.length && changed < MAX_CHANGES_PER_TICK) {
                long v = offsets[cursor];
                int d2 = (int) (v >> 21);
                if (d2 > wave2) {
                    break;
                }
                cursor++;

                int x = bx + (int) ((v >> 14) & 127L) - 64;
                int y = by + (int) ((v >> 7) & 127L) - 64;
                int z = bz + (int) (v & 127L) - 64;
                if (y < minY || y >= maxY) {
                    continue;
                }
                pos.set(x, y, z);
                if (!level.hasChunkAt(pos)) {
                    continue;
                }
                BlockState state = level.getBlockState(pos);
                if (state.isAir() || state.getDestroySpeed(level, pos) < 0.0F) {
                    continue;
                }
                level.setBlock(pos, Blocks.AIR.defaultBlockState(),
                        Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                changed++;
            }
        }
    }
}
