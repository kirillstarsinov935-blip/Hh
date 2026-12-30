package com.nothingleft.mod.network;

import com.nothingleft.mod.entity.NothingLeftEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.fml.network.NetworkEvent;
import net.minecraftforge.fml.network.PacketDistributor;

import java.util.function.Supplier;

/** Server-authoritative start/stop request for the shared companion petting interaction. */
public final class PettingPacket {
    private final int entityId;
    private final boolean active;

    public PettingPacket(int entityId, boolean active) {
        this.entityId = entityId;
        this.active = active;
    }

    public static void encode(PettingPacket packet, PacketBuffer buffer) {
        buffer.writeVarInt(packet.entityId);
        buffer.writeBoolean(packet.active);
    }

    public static PettingPacket decode(PacketBuffer buffer) {
        return new PettingPacket(buffer.readVarInt(), buffer.readBoolean());
    }

    public static void handle(PettingPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayerEntity player = context.getSender();
            if (player == null) return;
            NothingLeftEntity companion = player.getLevel().getEntitiesOfClass(
                NothingLeftEntity.class, player.getBoundingBox().inflate(5.0D),
                entity -> entity.getId() == packet.entityId && entity.isAlive()).stream()
                .findFirst().orElse(null);
            if (companion == null) return;
            if (packet.active) {
                companion.startPetting(player);
            } else {
                companion.stopPetting(player);
            }
        });
        context.setPacketHandled(true);
    }

    public static void send(int entityId, boolean active) {
        com.nothingleft.mod.NothingLeftMod.NETWORK.sendToServer(new PettingPacket(entityId, active));
    }
}