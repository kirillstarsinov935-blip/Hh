package ru.bedwarstraining;

import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.util.text.StringTextComponent;

public class ShopScreen extends Screen {
    public ShopScreen() { super(new StringTextComponent("BedWars Shop")); }

    @Override
    protected void init() {
        int left = this.width / 2 - 164;
        int top = this.height / 2 - 85;
        int buttonWidth = 160;
        int gap = 8;
        addBuy(left, top, buttonWidth, "Шерсть x16 — 4 железа", "wool");
        addBuy(left + buttonWidth + gap, top, buttonWidth, "Каменный меч — 10 железа", "stone_sword");
        addBuy(left, top + 25, buttonWidth, "Железный меч — 7 золота", "iron_sword");
        addBuy(left + buttonWidth + gap, top + 25, buttonWidth, "Кирка — 10 железа", "pickaxe");
        addBuy(left, top + 50, buttonWidth, "Топор — 10 железа", "axe");
        addBuy(left + buttonWidth + gap, top + 50, buttonWidth, "Золотое яблоко — 4 золота", "apple");
        addBuy(left, top + 75, buttonWidth, "TNT — 4 золота", "tnt");
        addBuy(left + buttonWidth + gap, top + 75, buttonWidth, "Лук + 8 стрел — 12 золота", "bow");
        addBuy(left, top + 100, buttonWidth, "Железная кираса — 12 золота", "armor");
        addBuy(left + buttonWidth + gap, top + 100, buttonWidth, "Эндер-жемчуг — 4 изумруда", "pearl");
        addButton(new Button(this.width / 2 - 70, top + 130, 140, 20,
                new StringTextComponent("Закрыть"), b -> this.onClose()));
    }

    private void addBuy(int x, int y, int width, String label, String id) {
        addButton(new Button(x, y, width, 20, new StringTextComponent(label),
                b -> BedWarsTraining.CHANNEL.sendToServer(new BuyItemPacket(id))));
    }

    @Override
    public void render(MatrixStack stack, int mouseX, int mouseY, float partialTicks) {
        this.renderBackground(stack);
        drawCenteredString(stack, this.font, "МАГАЗИН BEDWARS", this.width / 2, this.height / 2 - 105, 0xFFFFFF);
        drawCenteredString(stack, this.font, "Покупки действуют только во время матча BedWars", this.width / 2,
                this.height / 2 + 76, 0xCCCCCC);
        super.render(stack, mouseX, mouseY, partialTicks);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}