package ru.bedwarstraining;

import java.util.function.Supplier;

import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.fml.network.NetworkEvent;

public class BuyItemPacket {
    private final String itemId;

    public BuyItemPacket(String itemId) { this.itemId = itemId; }

    public static void encode(BuyItemPacket packet, PacketBuffer buffer) {
        buffer.writeUtf(packet.itemId, 32);
    }

    public static BuyItemPacket decode(PacketBuffer buffer) {
        return new BuyItemPacket(buffer.readUtf(32));
    }

    public static void handle(BuyItemPacket packet, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> {
            ServerPlayerEntity player = context.getSender();
            if (player != null) TrainingArena.purchase(player, packet.itemId);
        });
        context.setPacketHandled(true);
    }
}