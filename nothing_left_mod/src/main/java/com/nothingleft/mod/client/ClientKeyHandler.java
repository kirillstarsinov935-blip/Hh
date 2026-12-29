package com.nothingleft.mod.client;

import com.nothingleft.mod.NothingLeftMod;
import com.nothingleft.mod.entity.NothingLeftEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Hand;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Comparator;
import java.util.List;

@Mod.EventBusSubscriber(modid = NothingLeftMod.MODID, value = Dist.CLIENT)
public final class ClientKeyHandler {
    private ClientKeyHandler() { }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !ClientSetup.MOUNT_KEY.consumeClick()) return;

        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.level == null || minecraft.gameMode == null
                || minecraft.screen != null) return;

        List<NothingLeftEntity> nearby = minecraft.level.getEntitiesOfClass(
            NothingLeftEntity.class, minecraft.player.getBoundingBox().inflate(6.0D),
            entity -> entity.isAlive() && (entity.isPassenger() ? entity.getVehicle() == minecraft.player : true));
        NothingLeftEntity target = nearby.stream()
            .min(Comparator.comparingDouble(minecraft.player::distanceToSqr)).orElse(null);

        if (target != null) {
            // Use offhand so holding bread in the main hand still keeps its item-request function.
            minecraft.gameMode.interact(minecraft.player, target, Hand.OFF_HAND);
        }
    }
}
