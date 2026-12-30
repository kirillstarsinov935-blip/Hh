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
import java.util.ArrayList;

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
        String moodLine = "Настроение: " + companion.getMood() + "/100";
        int moodWidth = mc.font.width(moodLine);
        int moodX = mc.getWindow().getGuiScaledWidth() - moodWidth - 12;
        int moodY = 10;
        AbstractGui.fill(event.getMatrixStack(), moodX - 6, moodY - 4, moodX + moodWidth + 6, moodY + 11, 0x90000000);
        mc.font.drawShadow(event.getMatrixStack(), new StringTextComponent(moodLine), moodX, moodY, 0xFFFFFF);

        String line = companion.getSubtitleText();
        if (line == null || line.isEmpty()) return;

        int screenWidth = mc.getWindow().getGuiScaledWidth();
        int screenHeight = mc.getWindow().getGuiScaledHeight();
        int maxTextWidth = Math.max(72, screenWidth - 36);
        List<String> wrapped = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        for (String word : line.split("\\s+")) {
            String candidate = current.length() == 0 ? word : current + " " + word;
            if (current.length() > 0 && mc.font.width(candidate) > maxTextWidth) {
                wrapped.add(current.toString());
                current.setLength(0);
                current.append(word);
            } else {
                if (current.length() > 0) current.append(' ');
                current.append(word);
            }
        }
        if (current.length() > 0) wrapped.add(current.toString());

        int blockWidth = 0;
        for (String part : wrapped) blockWidth = Math.max(blockWidth, mc.font.width(part));
        int lineHeight = 10;
        int x = (screenWidth - blockWidth) / 2;
        int y = Math.max(8, screenHeight - 62 - (wrapped.size() - 1) * lineHeight);
        AbstractGui.fill(event.getMatrixStack(), x - 8, y - 5,
                x + blockWidth + 8, y + wrapped.size() * lineHeight + 3, 0xA0000000);
        for (int i = 0; i < wrapped.size(); i++) {
            int lineX = (screenWidth - mc.font.width(wrapped.get(i))) / 2;
            mc.font.drawShadow(event.getMatrixStack(), new StringTextComponent(wrapped.get(i)),
                    lineX, y + i * lineHeight, 0xFFFFFF);
        }
    }
}
