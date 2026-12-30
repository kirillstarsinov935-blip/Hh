package com.nothingleft.mod.network;

import com.nothingleft.mod.entity.NothingLeftEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.fml.network.NetworkEvent;

import java.util.function.Supplier;

/** A rate-limited, server-validated petting stroke, broadcast as a vanilla hand swing. */
public final class PettingStrokePacket {
    private final int entityId;
    private final Hand hand;

    public PettingStrokePacket(int entityId, Hand hand) {
        this.entityId = entityId;
        this.hand = hand == null ? Hand.MAIN_HAND : hand;
    }

    public static void encode(PettingStrokePacket packet, PacketBuffer buffer) {
        buffer.writeVarInt(packet.entityId);
        buffer.writeByte(packet.hand.ordinal());
    }

    public static PettingStrokePacket decode(PacketBuffer buffer) {
        int entityId = buffer.readVarInt();
        int handIndex = buffer.readUnsignedByte();
        Hand hand = handIndex < Hand.values().length ? Hand.values()[handIndex] : Hand.MAIN_HAND;
        return new PettingStrokePacket(entityId, hand);
    }

    public static void handle(PettingStrokePacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayerEntity player = context.getSender();
            if (player == null || player.getLevel().isClientSide) return;
            NothingLeftEntity companion = player.getLevel().getEntitiesOfClass(
                NothingLeftEntity.class, player.getBoundingBox().inflate(5.0D),
                entity -> entity.getId() == packet.entityId && entity.isAlive()).stream()
                .findFirst().orElse(null);
            if (companion != null) companion.handlePettingStroke(player, packet.hand);
        });
        context.setPacketHandled(true);
    }

    public static void send(int entityId, Hand hand) {
        com.nothingleft.mod.NothingLeftMod.NETWORK.sendToServer(new PettingStrokePacket(entityId, hand));
    }
}
