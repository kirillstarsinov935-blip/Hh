package ru.bedwarstraining;

import java.util.function.Supplier;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.fml.network.NetworkEvent;

public class StopTrainingPacket {
    public static void encode(StopTrainingPacket packet, PacketBuffer buffer) {}
    public static StopTrainingPacket decode(PacketBuffer buffer) { return new StopTrainingPacket(); }
    public static void handle(StopTrainingPacket packet, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> {
            ServerPlayerEntity player = context.getSender();
            if (player != null) TrainingArena.stop(player);
        });
        context.setPacketHandled(true);
    }
}