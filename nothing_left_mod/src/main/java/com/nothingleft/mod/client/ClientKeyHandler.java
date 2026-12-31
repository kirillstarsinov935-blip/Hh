package com.nothingleft.mod.client;
import com.nothingleft.mod.NothingLeftMod;
import com.nothingleft.mod.network.ShoulderReleasePacket;
import com.nothingleft.mod.network.PettingPacket;
import com.nothingleft.mod.network.PettingStrokePacket;
import com.nothingleft.mod.entity.NothingLeftEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.BufferUtils;
import java.nio.DoubleBuffer;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/** Cursor-driven petting mode. The camera is held still while the native cursor is visible. */
@Mod.EventBusSubscriber(modid = NothingLeftMod.MODID, value = Dist.CLIENT)
public final class ClientKeyHandler {
    private static UUID shoulderEntity;
    private static boolean pettingMode;
    private static int petEntityId = -1;
    private static float lockedYaw;
    private static float lockedPitch;
    private static int strokeCooldown;
    private static double lastCursorX = Double.NaN;
    private static double lastCursorY = Double.NaN;

    private ClientKeyHandler() { }
    public static boolean isOnShoulder(NothingLeftEntity entity) {
        return shoulderEntity != null && shoulderEntity.equals(entity.getUUID());
    }
    public static UUID getShoulderEntity() { return shoulderEntity; }
    public static void clearShoulder() { shoulderEntity = null; }

    private static void stopPetting() {
        Minecraft mc = Minecraft.getInstance();
        if (pettingMode && petEntityId >= 0) PettingPacket.send(petEntityId, false);
        pettingMode = false;
        petEntityId = -1;
        strokeCooldown = 0;
        lastCursorX = Double.NaN;
        lastCursorY = Double.NaN;
        if (mc.player != null && mc.screen == null) mc.mouseHandler.grabMouse();
    }

    @SubscribeEvent
    public static void onPettingClickInput(InputEvent.ClickInputEvent event) {
        if (pettingMode && (event.isAttack() || event.isUseItem())) event.setCanceled(true);
    }

    private static boolean cursorOverCompanion(Minecraft mc, NothingLeftEntity target,
                                                double cursorX, double cursorY) {
        net.minecraft.entity.Entity camera = mc.getCameraEntity();
        if (camera == null) return false;
        Vector3d forward = camera.getViewVector(1.0F).normalize();
        Vector3d right = new Vector3d(forward.z, 0.0D, -forward.x);
        if (right.lengthSqr() < 1.0E-6D) right = new Vector3d(1.0D, 0.0D, 0.0D);
        else right = right.normalize();
        Vector3d up = forward.cross(right).normalize();
        Vector3d cameraPos = camera.getEyePosition(1.0F);
        Vector3d center = new Vector3d(target.getX(), target.getY() + 0.90D, target.getZ());
        Vector3d relative = center.subtract(cameraPos);
        double depth = relative.dot(forward);
        if (depth <= 0.15D) return false;
        int screenWidth = mc.getWindow().getScreenWidth();
        int screenHeight = mc.getWindow().getScreenHeight();
        if (screenWidth <= 0 || screenHeight <= 0) return false;
        double focal = screenHeight / (2.0D * Math.tan(Math.toRadians(70.0D) * 0.5D));
        double centerX = screenWidth * 0.5D + relative.dot(right) * focal / depth;
        double centerY = screenHeight * 0.5D - relative.dot(up) * focal / depth;
        double halfWidth = 0.3375D * focal / depth * 1.25D;
        double halfHeight = 0.90D * focal / depth * 1.12D;
        return Math.abs(cursorX - centerX) <= halfWidth && Math.abs(cursorY - centerY) <= halfHeight;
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
                    lockedYaw = minecraft.player.yRot;
                    lockedPitch = minecraft.player.xRot;
                    lastCursorX = Double.NaN;
                    lastCursorY = Double.NaN;
                    PettingPacket.send(petEntityId, true);
                    minecraft.mouseHandler.releaseMouse();
                }
            }
        }
        if (pettingMode) {
            minecraft.player.yRot = lockedYaw;
            minecraft.player.yRotO = lockedYaw;
            minecraft.player.xRot = lockedPitch;
            minecraft.player.xRotO = lockedPitch;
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
                    // Keep the OS cursor in free mode while petting; Minecraft can
                    // otherwise re-grab it during a tick and make it appear stuck.
                    GLFW.glfwSetInputMode(window, GLFW.GLFW_CURSOR, GLFW.GLFW_CURSOR_NORMAL);
                    DoubleBuffer x = BufferUtils.createDoubleBuffer(1);
                    DoubleBuffer y = BufferUtils.createDoubleBuffer(1);
                    GLFW.glfwGetCursorPos(window, x, y);
                    // GLFW reports cursor coordinates in window-space units, while
                    // the projection below uses framebuffer pixels. Convert between them
                    // so cursor hit-testing stays aligned at every GUI scale / DPI setting.
                    double windowWidth = Math.max(1.0D, minecraft.getWindow().getWidth());
                    double windowHeight = Math.max(1.0D, minecraft.getWindow().getHeight());
                    double screenWidth = Math.max(1.0D, minecraft.getWindow().getScreenWidth());
                    double screenHeight = Math.max(1.0D, minecraft.getWindow().getScreenHeight());
                    double cursorX = x.get(0) * screenWidth / windowWidth;
                    double cursorY = y.get(0) * screenHeight / windowHeight;
                    double move = Double.isNaN(lastCursorX) ? 0.0D
                        : Math.abs(cursorX - lastCursorX) + Math.abs(cursorY - lastCursorY);
                    boolean dragging = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_1) == GLFW.GLFW_PRESS;
                    if (dragging && move >= 1.5D
                            && cursorOverCompanion(minecraft, (NothingLeftEntity) raw, cursorX, cursorY)
                            && strokeCooldown <= 0) {
                        PettingStrokePacket.send(petEntityId);
                        strokeCooldown = 8;
                    }
                    lastCursorX = cursorX;
                    lastCursorY = cursorY;
                    if (strokeCooldown > 0) strokeCooldown--;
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
