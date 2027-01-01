package ru.bedwarstraining;

import java.util.function.Supplier;

import net.minecraft.client.Minecraft;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.network.NetworkEvent;

public class OpenMenuPacket {
    public OpenMenuPacket() {
    }

    public static void encode(OpenMenuPacket packet, PacketBuffer buffer) {
    }

    public static OpenMenuPacket decode(PacketBuffer buffer) {
        return new OpenMenuPacket();
    }

    public static void handle(OpenMenuPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() ->
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                        () -> () -> Minecraft.getInstance().setScreen(new TrainingScreen())));
        context.setPacketHandled(true);
    }
}
