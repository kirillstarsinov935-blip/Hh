package ru.bedwarstraining;

import java.util.function.Supplier;
import net.minecraft.network.PacketBuffer;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraftforge.fml.network.NetworkEvent;

public class StartModePacket {
    private final String mode;
    public StartModePacket(String mode) { this.mode = mode; }
    public static void encode(StartModePacket packet, PacketBuffer buffer) { buffer.writeUtf(packet.mode, 64); }
    public static StartModePacket decode(PacketBuffer buffer) { return new StartModePacket(buffer.readUtf(64)); }
    public static void handle(StartModePacket packet, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> {
            ServerPlayerEntity player = context.getSender();
            if (player != null) TrainingArena.start(player, packet.mode);
        });
        context.setPacketHandled(true);
    }
}