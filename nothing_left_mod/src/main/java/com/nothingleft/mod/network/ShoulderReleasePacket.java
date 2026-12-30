package com.nothingleft.mod.network;

import com.nothingleft.mod.entity.NothingLeftEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraftforge.fml.network.NetworkEvent;
import net.minecraftforge.fml.network.PacketDistributor;

import java.util.UUID;
import java.util.function.Supplier;

/** Requests a server-authoritative release of the companion in front of its owner. */
public final class ShoulderReleasePacket {
    private final UUID entityId;

    public ShoulderReleasePacket(UUID entityId) {
        this.entityId = entityId;
    }

    public static void encode(ShoulderReleasePacket packet, PacketBuffer buffer) {
        buffer.writeUUID(packet.entityId);
    }

    public static ShoulderReleasePacket decode(PacketBuffer buffer) {
        return new ShoulderReleasePacket(buffer.readUUID());
    }

    public static void handle(ShoulderReleasePacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayerEntity player = context.getSender();
            if (player == null) return;
            NothingLeftEntity companion = player.getLevel().getEntitiesOfClass(
                NothingLeftEntity.class, player.getBoundingBox().inflate(8.0D),
                entity -> packet.entityId.equals(entity.getUUID()) && entity.isAlive()
                    && entity.isOwner(player)).stream().findFirst().orElse(null);
            if (companion == null) return;

            Vector3d look = player.getLookAngle();
            double horizontalLength = Math.sqrt(look.x * look.x + look.z * look.z);
            if (horizontalLength < 1.0E-5D) return;
            double dx = look.x / horizontalLength;
            double dz = look.z / horizontalLength;
            double x = player.getX() + dx * 1.45D;
            double z = player.getZ() + dz * 1.45D;
            BlockPos feet = new BlockPos(x, player.getY(), z);

            // If the space directly ahead is blocked, try the adjacent side spaces.
            BlockPos chosen = null;
            BlockPos[] candidates = {
                feet, feet.east(), feet.west(), feet.north(), feet.south()
            };
            for (BlockPos candidate : candidates) {
                if (player.getLevel().getBlockState(candidate).getCollisionShape(player.getLevel(), candidate).isEmpty()
                        && player.getLevel().getBlockState(candidate.above()).getCollisionShape(player.getLevel(), candidate.above()).isEmpty()
                        && !player.getLevel().getBlockState(candidate.below()).getCollisionShape(player.getLevel(), candidate.below()).isEmpty()) {
                    chosen = candidate;
                    break;
                }
            }
            if (chosen == null) chosen = feet;
            companion.stopRiding();
            companion.moveTo(chosen.getX() + 0.5D, chosen.getY(), chosen.getZ() + 0.5D,
                player.yRot, 0.0F);
            companion.setDeltaMovement(Vector3d.ZERO);
            companion.hasImpulse = true;
            companion.setFollowing(true);
        });
        context.setPacketHandled(true);
    }

    public static void send(UUID entityId) {
        com.nothingleft.mod.NothingLeftMod.NETWORK.sendToServer(new ShoulderReleasePacket(entityId));
    }
}