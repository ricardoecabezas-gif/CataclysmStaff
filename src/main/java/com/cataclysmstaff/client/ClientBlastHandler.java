package com.cataclysmstaff.client;

import com.cataclysmstaff.CataclysmStaffItem;
import com.cataclysmstaff.CataclysmStaffMod;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ComputeFovModifierEvent;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

@Mod.EventBusSubscriber(modid = CataclysmStaffMod.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ClientBlastHandler {
    private static final List<ClientBlast> BLASTS = new ArrayList<>();

    public static void start(double x, double y, double z, int radius) {
        BLASTS.add(new ClientBlast(new Vec3(x, y, z), radius));
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            BLASTS.clear();
            return;
        }
        if (mc.isPaused()) {
            return;
        }
        Iterator<ClientBlast> it = BLASTS.iterator();
        while (it.hasNext()) {
            ClientBlast blast = it.next();
            blast.tick(mc.level);
            if (blast.isDone()) {
                it.remove();
            }
        }
    }

    /** Temblor de camara. */
    @SubscribeEvent
    public static void onCameraAngles(ViewportEvent.ComputeCameraAngles event) {
        if (BLASTS.isEmpty()) {
            return;
        }
        float partial = (float) event.getPartialTick();
        Vec3 cam = event.getCamera().getPosition();
        float shake = 0.0F;
        for (ClientBlast blast : BLASTS) {
            shake = Math.max(shake, blast.shake(cam, partial));
        }
        if (shake <= 0.001F) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        float t = (mc.level != null ? mc.level.getGameTime() : 0L) + partial;
        event.setYaw(event.getYaw() + Mth.sin(t * 2.3F) * shake);
        event.setPitch(event.getPitch() + Mth.cos(t * 2.9F) * shake);
        event.setRoll(event.getRoll() + Mth.sin(t * 3.7F) * shake * 0.6F);
    }

    /** Destello blanco-azulado de pantalla en el momento de la explosion. */
    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        if (BLASTS.isEmpty()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            return;
        }
        float partial = event.getPartialTick();
        Vec3 eye = mc.player.getEyePosition(partial);
        float a = 0.0F;
        for (ClientBlast blast : BLASTS) {
            a = Math.max(a, blast.flash(eye, partial));
        }
        if (a <= 0.01F) {
            return;
        }
        int alpha = (int) (Mth.clamp(a, 0.0F, 1.0F) * 255.0F);
        int w = event.getWindow().getGuiScaledWidth();
        int h = event.getWindow().getGuiScaledHeight();
        event.getGuiGraphics().fill(0, 0, w, h, (alpha << 24) | 0xE6F4FF);
    }

    /** Pequeno zoom de camara mientras se carga el baculo. */
    @SubscribeEvent
    public static void onFov(ComputeFovModifierEvent event) {
        Player player = event.getPlayer();
        if (player.isUsingItem() && player.getUseItem().getItem() instanceof CataclysmStaffItem) {
            int elapsed = player.getUseItem().getUseDuration() - player.getUseItemRemainingTicks();
            float f = Mth.clamp(elapsed / (float) CataclysmStaffItem.CHARGE_TICKS, 0.0F, 1.0F);
            event.setNewFovModifier(event.getNewFovModifier() * (1.0F - 0.14F * f * f));
        }
    }
}
