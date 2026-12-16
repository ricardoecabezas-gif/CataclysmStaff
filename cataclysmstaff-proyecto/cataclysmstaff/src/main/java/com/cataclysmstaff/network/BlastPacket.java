package com.cataclysmstaff.network;

import com.cataclysmstaff.client.ClientBlastHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Server -> client: "empieza el cataclismo aqui" (todo el VFX se genera en el cliente). */
public class BlastPacket {
    public final double x;
    public final double y;
    public final double z;
    public final int radius;

    public BlastPacket(double x, double y, double z, int radius) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.radius = radius;
    }

    public static void encode(BlastPacket packet, FriendlyByteBuf buf) {
        buf.writeDouble(packet.x);
        buf.writeDouble(packet.y);
        buf.writeDouble(packet.z);
        buf.writeVarInt(packet.radius);
    }

    public static BlastPacket decode(FriendlyByteBuf buf) {
        return new BlastPacket(buf.readDouble(), buf.readDouble(), buf.readDouble(), buf.readVarInt());
    }

    public static void handle(BlastPacket packet, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientBlastHandler.start(packet.x, packet.y, packet.z, packet.radius)));
        ctx.get().setPacketHandled(true);
    }
}
