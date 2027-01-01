package ru.bedwarstraining;

import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.util.text.StringTextComponent;

public class TrainingScreen extends Screen {
    public TrainingScreen() { super(new StringTextComponent("BedWars Training")); }

    @Override
    protected void init() {
        int left = this.width / 2 - 105;
        addButton(new Button(left, 50, 100, 20, new StringTextComponent("PvP / Дуэль"), b -> TrainingStats.start("PvP / Дуэль")));
        addButton(new Button(left + 110, 50, 100, 20, new StringTextComponent("Bridging"), b -> TrainingStats.start("Bridging")));
        addButton(new Button(left, 75, 100, 20, new StringTextComponent("Aim"), b -> TrainingStats.start("Aim")));
        addButton(new Button(left + 110, 75, 100, 20, new StringTextComponent("BedWars"), b -> TrainingStats.start("BedWars")));
        addButton(new Button(left, 100, 210, 20, new StringTextComponent("Тест комбы"), b -> TrainingStats.start("Тест комбы")));
        addButton(new Button(left, 130, 100, 20, new StringTextComponent("Сложность: " + TrainingStats.difficulty), b -> {
            String[] levels = {"Лёгкая", "Обычная", "Сложная"};
            int i = 0;
            for (int n = 0; n < levels.length; n++) if (levels[n].equals(TrainingStats.difficulty)) i = n;
            TrainingStats.difficulty = levels[(i + 1) % levels.length];
            b.setMessage(new StringTextComponent("Сложность: " + TrainingStats.difficulty));
        }));
        addButton(new Button(left + 110, 130, 100, 20, new StringTextComponent("Стоп"), b -> TrainingStats.stop()));
        addButton(new Button(left, 155, 100, 20, new StringTextComponent("Сбросить"), b -> { TrainingStats.reset(); this.init(this.minecraft, this.width, this.height); }));
        addButton(new Button(left + 110, 155, 100, 20, new StringTextComponent("Закрыть"), b -> this.onClose()));
    }

    @Override
    public void render(MatrixStack stack, int mouseX, int mouseY, float partialTicks) {
        this.renderBackground(stack);
        drawCenteredString(stack, this.font, "BEDWARS TRAINING", this.width / 2, 20, 0xFFFFFF);
        drawCenteredString(stack, this.font, "Режим: " + TrainingStats.mode + (TrainingStats.running ? "  [АКТИВЕН]" : "  [ОЖИДАНИЕ]"), this.width / 2, 185, 0xFFFFFF);
        drawCenteredString(stack, this.font, "Время: " + TrainingStats.seconds() + " сек. | Удары: " + TrainingStats.hits + " | Комбо: " + TrainingStats.combo, this.width / 2, 199, 0xCCCCCC);
        drawCenteredString(stack, this.font, "Лучшее комбо: " + TrainingStats.bestCombo, this.width / 2, 213, 0xCCCCCC);
        drawCenteredString(stack, this.font, "Блоки поставлены: " + TrainingStats.blocksPlaced + " | сломаны: " + TrainingStats.blocksBroken, this.width / 2, 227, 0xCCCCCC);
        super.render(stack, mouseX, mouseY, partialTicks);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
