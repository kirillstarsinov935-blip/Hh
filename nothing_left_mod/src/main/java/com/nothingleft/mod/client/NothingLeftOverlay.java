package com.nothingleft.mod.client;

import com.nothingleft.mod.NothingLeftMod;
import com.nothingleft.mod.entity.NothingLeftEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.util.text.StringTextComponent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;

@Mod.EventBusSubscriber(modid = NothingLeftMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class NothingLeftOverlay {
    private NothingLeftOverlay() { }

    @SubscribeEvent
    public static void onOverlay(RenderGameOverlayEvent.Post event) {
        if (event.getType() != RenderGameOverlayEvent.ElementType.ALL) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;

        List<NothingLeftEntity> nearby = mc.level.getEntitiesOfClass(
            NothingLeftEntity.class, mc.player.getBoundingBox().inflate(64.0D));
        NothingLeftEntity companion = null;
        double best = Double.MAX_VALUE;
        for (NothingLeftEntity candidate : nearby) {
            double distance = mc.player.distanceToSqr(candidate);
            if (distance < best) {
                best = distance;
                companion = candidate;
            }
        }
        if (companion == null) return;
        String line = companion.getSubtitleText();
        if (line == null || line.isEmpty()) return;

        int width = mc.font.width(line);
        int x = (mc.getWindow().getGuiScaledWidth() - width) / 2;
        int y = mc.getWindow().getGuiScaledHeight() - 62;
        AbstractGui.fill(event.getMatrixStack(), x - 8, y - 5, x + width + 8, y + 13, 0xA0000000);
        mc.font.drawShadow(event.getMatrixStack(), new StringTextComponent(line), x, y, 0xFFFFFF);
    }
}
