package com.nothingleft.mod.client;

import com.nothingleft.mod.NothingLeftMod;
import com.nothingleft.mod.entity.NothingLeftEntity;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Draws the selected companion locally; the server never mounts the entity. */
@Mod.EventBusSubscriber(modid = NothingLeftMod.MODID, value = Dist.CLIENT)
public final class ShoulderRenderHandler {
    private ShoulderRenderHandler() { }

    @SubscribeEvent
    public static void onRenderPlayer(RenderPlayerEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || event.getPlayer() != mc.player || mc.level == null) return;
        java.util.UUID id = ClientKeyHandler.getShoulderEntity();
        if (id == null) return;
        net.minecraft.entity.Entity found = mc.level.getEntity(id);
        if (!(found instanceof NothingLeftEntity) || !found.isAlive()) {
            ClientKeyHandler.clearShoulder();
            return;
        }
        NothingLeftRenderer.renderOnShoulder(event.getMatrixStack(), event.getBuffers(), event.getLight());
    }
}