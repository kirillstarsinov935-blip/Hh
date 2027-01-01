package ru.bedwarstraining;

import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.util.text.StringTextComponent;

public class TrainingScreen extends Screen {
    public TrainingScreen() { super(new StringTextComponent("BedWars Training")); }

    @Override
    protected void init() {
        int left = this.width / 2 - 150;
        int w = 96;
        int gap = 6;
        addMode(left, 48, w, "PvP / Дуэль");
        addMode(left + w + gap, 48, w, "Тест комбы");
        addMode(left + (w + gap) * 2, 48, w, "Knockback");
        addMode(left, 73, w, "Aim");
        addMode(left + w + gap, 73, w, "Bridging");
        addMode(left + (w + gap) * 2, 73, w, "BedWars");
        addMode(left, 98, w, "Speed Bridge");
        addMode(left + w + gap, 98, w, "Breezily");
        addMode(left + (w + gap) * 2, 98, w, "God Bridge");

        addButton(new Button(left, 130, 145, 20,
                new StringTextComponent("Сложность: " + TrainingStats.difficulty), b -> {
            String[] levels = {"Лёгкая", "Обычная", "Сложная"};
            int i = 0;
            for (int n = 0; n < levels.length; n++) if (levels[n].equals(TrainingStats.difficulty)) i = n;
            TrainingStats.difficulty = levels[(i + 1) % levels.length];
            b.setMessage(new StringTextComponent("Сложность: " + TrainingStats.difficulty));
        }));
        addButton(new Button(left + 151, 130, 145, 20,
                new StringTextComponent("Стоп"), b -> {
            TrainingStats.stop();
            BedWarsTraining.CHANNEL.sendToServer(new StopTrainingPacket());
        }));
        addButton(new Button(left, 155, 145, 20,
                new StringTextComponent("Сбросить"), b -> TrainingStats.reset()));
        addButton(new Button(left + 151, 155, 145, 20,
                new StringTextComponent("Закрыть"), b -> this.onClose()));
    }

    private void addMode(int x, int y, int width, String name) {
        addButton(new Button(x, y, width, 20, new StringTextComponent(name), b -> {
            TrainingStats.start(name);
            BedWarsTraining.CHANNEL.sendToServer(new StartModePacket(name));
            Minecraft.getInstance().setScreen(null);
        }));
    }

    @Override
    public void render(MatrixStack stack, int mouseX, int mouseY, float partialTicks) {
        this.renderBackground(stack);
        drawCenteredString(stack, this.font, "BEDWARS TRAINING", this.width / 2, 20, 0xFFFFFF);
        drawCenteredString(stack, this.font,
                "Режим: " + TrainingStats.mode + (TrainingStats.running ? "  [АКТИВЕН]" : "  [ОЖИДАНИЕ]"),
                this.width / 2, 185, 0xFFFFFF);
        drawCenteredString(stack, this.font,
                "Время: " + TrainingStats.seconds() + " сек. | Попадания: " + TrainingStats.hits
                        + " | Комбо: " + TrainingStats.combo + " | Лучшее: " + TrainingStats.bestCombo,
                this.width / 2, 199, 0xCCCCCC);
        drawCenteredString(stack, this.font,
                "Блоки: +" + TrainingStats.blocksPlaced + " / -" + TrainingStats.blocksBroken
                        + " | Ошибки: " + TrainingStats.errors,
                this.width / 2, 213, 0xCCCCCC);
        super.render(stack, mouseX, mouseY, partialTicks);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
