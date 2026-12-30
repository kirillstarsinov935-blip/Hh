package com.nothingleft.mod.network;
import com.nothingleft.mod.entity.NothingLeftEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.fml.network.NetworkEvent;
import java.util.function.Supplier;

/** Server-validated cursor stroke; it triggers affection, sound and a brief squash reaction. */
public final class PettingStrokePacket {
    private final int entityId;
    public PettingStrokePacket(int entityId) { this.entityId = entityId; }
    public static void encode(PettingStrokePacket packet, PacketBuffer buffer) {
        buffer.writeVarInt(packet.entityId);
    }
    public static PettingStrokePacket decode(PacketBuffer buffer) {
        return new PettingStrokePacket(buffer.readVarInt());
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
            if (companion != null) companion.handlePettingStroke(player);
        });
        context.setPacketHandled(true);
    }
    public static void send(int entityId) {
        com.nothingleft.mod.NothingLeftMod.NETWORK.sendToServer(new PettingStrokePacket(entityId));
    }
}
