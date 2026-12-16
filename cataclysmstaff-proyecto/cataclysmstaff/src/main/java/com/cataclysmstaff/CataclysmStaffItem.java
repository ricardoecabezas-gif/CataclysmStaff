package com.cataclysmstaff;

import com.cataclysmstaff.effects.ChargeEffects;
import com.cataclysmstaff.registry.ModSounds;
import com.cataclysmstaff.server.BlastManager;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundStopSoundPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class CataclysmStaffItem extends Item {
    /** Ticks para la carga completa (60 ticks = 3 segundos). */
    public static final int CHARGE_TICKS = 60;
    /** Si sueltas antes de esto no pasa nada (evita disparos accidentales). */
    public static final int MIN_CHARGE_TICKS = 10;

    public CataclysmStaffItem(Properties properties) {
        super(properties);
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.SPEAR;
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 72000;
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        player.startUsingItem(hand);
        if (!level.isClientSide) {
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    ModSounds.STAFF_CHARGE.get(), SoundSource.PLAYERS, 2.0F, 1.0F);
        }
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int remaining) {
        int elapsed = getUseDuration(stack) - remaining;
        if (level.isClientSide) {
            ChargeEffects.spawn(level, entity, elapsed);
        } else if (elapsed == CHARGE_TICKS) {
            // "Ping" de carga completa
            level.playSound(null, entity.getX(), entity.getY(), entity.getZ(),
                    SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 3.0F, 0.6F);
            level.playSound(null, entity.getX(), entity.getY(), entity.getZ(),
                    SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 3.0F, 0.5F);
        }
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
        if (level.isClientSide || !(level instanceof ServerLevel serverLevel)) {
            return;
        }
        int elapsed = getUseDuration(stack) - timeLeft;
        stopChargeSound(serverLevel, entity);
        if (elapsed < MIN_CHARGE_TICKS) {
            return;
        }

        float charge = Math.min(1.0F, (float) elapsed / (float) CHARGE_TICKS);
        int maxRadius = StaffConfig.BLAST_RADIUS.get();
        int radius = Math.max(5, Math.round(maxRadius * charge));

        Vec3 center = computeCenter(serverLevel, entity);
        BlastManager.start(serverLevel, center, radius, entity);

        entity.swing(entity.getUsedItemHand());
        if (entity instanceof Player player) {
            player.getCooldowns().addCooldown(this, StaffConfig.COOLDOWN_TICKS.get());
        }
    }

    private static Vec3 computeCenter(ServerLevel level, LivingEntity caster) {
        if (StaffConfig.CENTER_ON_PLAYER.get()) {
            return caster.position().add(0.0D, 0.5D, 0.0D);
        }
        Vec3 eye = caster.getEyePosition();
        Vec3 look = caster.getLookAngle();
        Vec3 end = eye.add(look.scale(64.0D));
        BlockHitResult hit = level.clip(new ClipContext(eye, end,
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, caster));
        if (hit.getType() == HitResult.Type.MISS) {
            return eye.add(look.scale(40.0D));
        }
        Vec3 normal = Vec3.atLowerCornerOf(hit.getDirection().getNormal());
        return hit.getLocation().add(normal.scale(1.0D));
    }

    private static void stopChargeSound(ServerLevel level, LivingEntity entity) {
        ClientboundStopSoundPacket packet =
                new ClientboundStopSoundPacket(ModSounds.STAFF_CHARGE.getId(), SoundSource.PLAYERS);
        for (ServerPlayer p : level.players()) {
            if (p.distanceToSqr(entity) < 128.0D * 128.0D) {
                p.connection.send(packet);
            }
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.cataclysmstaff.cataclysm_staff.tooltip1").withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("item.cataclysmstaff.cataclysm_staff.tooltip2").withStyle(ChatFormatting.GRAY));
    }
}
