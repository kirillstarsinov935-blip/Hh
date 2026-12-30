package com.nothingleft.mod.client;

import com.nothingleft.mod.NothingLeftMod;
import com.nothingleft.mod.network.ShoulderReleasePacket;
import com.nothingleft.mod.network.PettingPacket;
import com.nothingleft.mod.network.PettingStrokePacket;
import com.nothingleft.mod.entity.NothingLeftEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Hand;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/** Client-side companion controls, including synchronized petting gestures. */
@Mod.EventBusSubscriber(modid = NothingLeftMod.MODID, value = Dist.CLIENT)
public final class ClientKeyHandler {
    private static UUID shoulderEntity;
    private static boolean pettingMode;
    private static int petEntityId = -1;
    private static int mainHandCooldown;
    private static int offHandCooldown;

    private ClientKeyHandler() { }

    public static boolean isOnShoulder(NothingLeftEntity entity) {
        return shoulderEntity != null && shoulderEntity.equals(entity.getUUID());
    }

    public static UUID getShoulderEntity() { return shoulderEntity; }
    public static void clearShoulder() { shoulderEntity = null; }

    private static void stopPetting() {
        if (pettingMode && petEntityId >= 0) PettingPacket.send(petEntityId, false);
        pettingMode = false;
        petEntityId = -1;
        mainHandCooldown = 0;
        offHandCooldown = 0;
    }

    @SubscribeEvent
    public static void onPettingClickInput(InputEvent.ClickInputEvent event) {
        if (pettingMode && (event.isAttack() || event.isUseItem())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.level == null || minecraft.screen != null) {
            ClientSetup.MENU_KEY.consumeClick();
            ClientSetup.MOUNT_KEY.consumeClick();
            ClientSetup.PET_KEY.consumeClick();
            if (pettingMode) stopPetting();
            return;
        }
        if (ClientSetup.MENU_KEY.consumeClick()) {
            if (pettingMode) stopPetting();
            minecraft.setScreen(new NothingLeftMenuScreen());
            return;
        }

        if (ClientSetup.PET_KEY.consumeClick()) {
            if (pettingMode) {
                stopPetting();
            } else if (minecraft.player.getMainHandItem().isEmpty()
                    && minecraft.player.getOffhandItem().isEmpty()) {
                List<NothingLeftEntity> nearby = minecraft.level.getEntitiesOfClass(
                    NothingLeftEntity.class, minecraft.player.getBoundingBox().inflate(3.5D),
                    entity -> entity.isAlive() && !entity.isPassenger()
                        && minecraft.player.distanceToSqr(entity) <= 12.25D);
                NothingLeftEntity target = nearby.stream()
                    .min(Comparator.comparingDouble(minecraft.player::distanceToSqr)).orElse(null);
                if (target != null) {
                    pettingMode = true;
                    petEntityId = target.getId();
                    PettingPacket.send(petEntityId, true);
                }
            }
        }

        if (pettingMode) {
            if (!minecraft.player.getMainHandItem().isEmpty()
                    || !minecraft.player.getOffhandItem().isEmpty()) {
                stopPetting();
            } else {
                net.minecraft.entity.Entity raw = minecraft.level.getEntity(petEntityId);
                if (!(raw instanceof NothingLeftEntity) || !raw.isAlive()
                        || minecraft.player.distanceToSqr(raw) > 20.25D) {
                    stopPetting();
                } else {
                    long window = minecraft.getWindow().getWindow();
                    if (GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_1) == GLFW.GLFW_PRESS) {
                        if (mainHandCooldown <= 0) {
                            minecraft.player.swing(Hand.OFF_HAND);
                            PettingStrokePacket.send(petEntityId, Hand.OFF_HAND);
                            mainHandCooldown = 7;
                        }
                    }
                    if (GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_2) == GLFW.GLFW_PRESS) {
                        if (offHandCooldown <= 0) {
                            minecraft.player.swing(Hand.MAIN_HAND);
                            PettingStrokePacket.send(petEntityId, Hand.MAIN_HAND);
                            offHandCooldown = 7;
                        }
                    }
                    if (mainHandCooldown > 0) mainHandCooldown--;
                    if (offHandCooldown > 0) offHandCooldown--;
                }
            }
        }

        if (!ClientSetup.MOUNT_KEY.consumeClick()) return;
        if (shoulderEntity != null) {
            UUID releasedEntity = shoulderEntity;
            shoulderEntity = null;
            ShoulderReleasePacket.send(releasedEntity);
            return;
        }
        List<NothingLeftEntity> nearby = minecraft.level.getEntitiesOfClass(
            NothingLeftEntity.class, minecraft.player.getBoundingBox().inflate(6.0D),
            entity -> entity.isAlive() && !entity.isPassenger());
        NothingLeftEntity target = nearby.stream()
            .min(Comparator.comparingDouble(minecraft.player::distanceToSqr)).orElse(null);
        if (target != null) shoulderEntity = target.getUUID();
    }
}