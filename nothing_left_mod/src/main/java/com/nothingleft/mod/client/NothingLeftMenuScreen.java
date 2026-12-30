package com.nothingleft.mod.client;

import com.nothingleft.mod.entity.NothingLeftEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.client.util.math.MatrixStack;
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
        int buttonWidth = 148;
        int gap = 8;
        int left = this.width / 2 - buttonWidth - gap / 2;
        int right = this.width / 2 + gap / 2;
        int top = 72;
        int row = 25;
        String[][] actions = {
            {"Иди за мной", "иди за мной"}, {"Собирай дерево", "добудь дерево"},
            {"Добывай руду", "добывай руду"}, {"Защищай меня", "защищай меня"},
            {"Пойдём гулять", "пойдём гулять"}, {"Помоги мне", "помоги мне"},
            {"Вернись ко мне", "вернись ко мне"}, {"Остановись", "остановись"},
            {"Поспи", "поспи"}, {"Мой инвентарь", "инвентарь"},
            {"Отдай ресурсы", "отдай ресурсы"}, {"В сундук", "сложи в сундук"},
            {"А давай займёмся се..", "а давай займёмся се.."}
        };
        for (int i = 0; i < actions.length; i++) {
            final String command = actions[i][1];
            int x = (i % 2 == 0) ? left : right;
            int y = top + (i / 2) * row;
            this.addButton(new Button(x, y, buttonWidth, 20,
                    new StringTextComponent(actions[i][0]), button -> sendCommand(command)));
        }
        this.addButton(new Button(this.width / 2 - 60, this.height - 27, 120, 20,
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
        drawCenteredString(matrixStack, this.font, "Nothing_left — управление", this.width / 2, 15, 0xFFFFFF);
        NothingLeftEntity entity = findCompanion();
        if (entity == null) {
            drawCenteredString(matrixStack, this.font, "Компаньон не найден рядом", this.width / 2, 38, 0xFF7777);
        } else {
            drawCenteredString(matrixStack, this.font,
                    "Настроение: " + entity.getMood() + "%   Усталость: " + entity.getFatiguePercent() + "%",
                    this.width / 2, 34, 0xFFFFFF);
            String state = entity.getFatiguePercent() >= 95 ? "Очень устал"
                    : entity.getFatiguePercent() >= 70 ? "Устал"
                    : entity.getMood() < 25 ? "Раздражён"
                    : entity.getMood() >= 75 ? "В хорошем настроении" : "В порядке";
            drawCenteredString(matrixStack, this.font, "Состояние: " + state, this.width / 2, 49, 0xAAAAAA);
        }
        super.render(matrixStack, mouseX, mouseY, partialTicks);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
