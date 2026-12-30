package com.nothingleft.mod.client;

import com.nothingleft.mod.entity.NothingLeftEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.button.Button;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.util.text.StringTextComponent;

import java.util.Comparator;
import java.util.List;

public class NothingLeftMenuScreen extends Screen {
    public NothingLeftMenuScreen() {
        super(new StringTextComponent("Nothing_left"));
    }

    @Override
    protected void init() {
        super.init();
        int gap = 6;
        int buttonWidth = Math.max(78, Math.min(128, (this.width - 24 - gap * 2) / 3));
        int left = (this.width - (buttonWidth * 3 + gap * 2)) / 2;
        int top = 92;
        int row = 23;
        String[][] actions = {
            {"За мной", "иди за мной"}, {"Дерево", "добудь дерево"}, {"Руда", "добывай руду"},
            {"Защита", "защищай меня"}, {"Гулять", "пойдём гулять"}, {"Помоги", "помоги мне"},
            {"Ко мне", "вернись ко мне"}, {"Стой", "остановись"}, {"Поспи", "поспи"},
            {"Инвентарь", "инвентарь"}, {"Отдай всё", "отдай ресурсы"}, {"В сундук", "сложи в сундук"},
            {"Секретная фраза", "а давай займёмся се.."}
        };
        for (int i = 0; i < actions.length; i++) {
            final String command = actions[i][1];
            int x = left + (i % 3) * (buttonWidth + gap);
            int y = top + (i / 3) * row;
            this.addButton(new Button(x, y, buttonWidth, 18,
                    new StringTextComponent(actions[i][0]), button -> sendCommand(command)));
        }
        this.addButton(new Button(this.width / 2 - 60, this.height - 25, 120, 18,
                new StringTextComponent("Закрыть"), button -> this.onClose()));
    }

    private void sendCommand(String command) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player != null) minecraft.player.chat("/text " + command);
        this.onClose();
    }

    private NothingLeftEntity findCompanion() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.level == null) return null;
        List<NothingLeftEntity> nearby = minecraft.level.getEntitiesOfClass(
                NothingLeftEntity.class, minecraft.player.getBoundingBox().inflate(64.0D),
                entity -> entity.isAlive());
        return nearby.stream().min(Comparator.comparingDouble(minecraft.player::distanceToSqr)).orElse(null);
    }

    @Override
    public void render(MatrixStack matrixStack, int mouseX, int mouseY, float partialTicks) {
        this.renderBackground(matrixStack);
        drawCenteredString(matrixStack, this.font, "Nothing_left — взаимодействие", this.width / 2, 12, 0xFFFFFF);
        NothingLeftEntity entity = findCompanion();
        if (entity == null) {
            drawCenteredString(matrixStack, this.font, "Компаньон не найден рядом", this.width / 2, 34, 0xFF7777);
        } else {
            drawCenteredString(matrixStack, this.font,
                    "Настроение: " + entity.getMood() + "/100   Усталость: " + entity.getFatiguePercent() + "%",
                    this.width / 2, 30, 0xFFFFFF);
            drawCenteredString(matrixStack, this.font,
                    "Занятие: " + entity.getCurrentActivityText(), this.width / 2, 45, 0xDDDDDD);
            drawCenteredString(matrixStack, this.font,
                    "Отношение: " + entity.getRelationshipText()
                            + "   Сумка: " + entity.getInventoryUsedSlots() + "/27",
                    this.width / 2, 60, 0xAAAAAA);
        }
        super.render(matrixStack, mouseX, mouseY, partialTicks);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
