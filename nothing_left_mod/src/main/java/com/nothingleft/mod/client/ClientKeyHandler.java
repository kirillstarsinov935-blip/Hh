package com.nothingleft.mod.client;

import com.nothingleft.mod.NothingLeftMod;
import com.nothingleft.mod.entity.NothingLeftEntity;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/** Client-only shoulder toggle. No entity interaction or server packet is sent. */
@Mod.EventBusSubscriber(modid = NothingLeftMod.MODID, value = Dist.CLIENT)
public final class ClientKeyHandler {
    private static UUID shoulderEntity;

    private ClientKeyHandler() { }

    public static boolean isOnShoulder(NothingLeftEntity entity) {
        return shoulderEntity != null && shoulderEntity.equals(entity.getUUID());
    }

    public static UUID getShoulderEntity() {
        return shoulderEntity;
    }

    public static void clearShoulder() {
        shoulderEntity = null;
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !ClientSetup.MOUNT_KEY.consumeClick()) return;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.level == null || minecraft.screen != null) return;

        if (shoulderEntity != null) {
            shoulderEntity = null;
            return;
        }

        List<NothingLeftEntity> nearby = minecraft.level.getEntitiesOfClass(
            NothingLeftEntity.class, minecraft.player.getBoundingBox().inflate(6.0D),
            entity -> entity.isAlive() && !entity.isPassenger());
        NothingLeftEntity target = nearby.stream()
            .min(Comparator.comparingDouble(minecraft.player::distanceToSqr)).orElse(null);
        if (target != null) {
            shoulderEntity = target.getUUID();
        }
    }
}