package com.nothingleft.mod.client;

import com.nothingleft.mod.command.NothingLeftCommand;
import com.nothingleft.mod.entity.NothingLeftEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.client.gui.widget.TextFieldWidget;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.util.text.StringTextComponent;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class NothingLeftMenuScreen extends Screen {
    private TextFieldWidget searchField;
    private List<String> filtered = new ArrayList<>();
    private int page;
    private static final int PAGE_SIZE = 20;
    private final List<Button> phraseButtons = new ArrayList<>();
    private Button previousButton;
    private Button nextButton;
    private Button closeButton;
    private Button skinButton;

    public NothingLeftMenuScreen() {
        super(new StringTextComponent("Nothing_left"));
    }

    @Override
    protected void init() {
        super.init();
        int margin = 12;
        this.searchField = new TextFieldWidget(this.font, margin, 78,
                this.width - margin * 2, 18, new StringTextComponent("Поиск фразы"));
        this.searchField.setMaxLength(80);
        this.searchField.setResponder(value -> {
            page = 0;
            refreshPhraseButtons();
        });
        this.addButton(this.searchField);

        int gap = 6;
        int buttonWidth = (this.width - margin * 2 - gap * 3) / 4;
        int top = 104;
        int rowHeight = 22;
        for (int i = 0; i < PAGE_SIZE; i++) {
            final int slot = i;
            int x = margin + (i % 4) * (buttonWidth + gap);
            int y = top + (i / 4) * rowHeight;
            Button button = new Button(x, y, buttonWidth, 19, new StringTextComponent(""),
                    b -> sendCommand(getPhraseForSlot(slot)));
            phraseButtons.add(this.addButton(button));
        }
        previousButton = this.addButton(new Button(this.width / 2 - 92, this.height - 25,
                58, 18, new StringTextComponent("< Назад"), b -> {
                    if (page > 0) { page--; refreshPhraseButtons(); }
                }));
        nextButton = this.addButton(new Button(this.width / 2 - 30, this.height - 25,
                58, 18, new StringTextComponent("Далее >"), b -> {
                    if ((page + 1) * PAGE_SIZE < filtered.size()) { page++; refreshPhraseButtons(); }
                }));
        skinButton = this.addButton(new Button(this.width - 112, 22, 100, 18,
                new StringTextComponent("Скин: Billy"), b -> {
                    NothingLeftEntity companion = findCompanion();
                    if (companion != null) {
                        int next = (companion.getSkinId() + 1) % 5;
                        sendCommand("/skin " + next);
                    }
                }));
        closeButton = this.addButton(new Button(this.width / 2 + 32, this.height - 25,
                60, 18, new StringTextComponent("Закрыть"), b -> this.onClose()));
        refreshPhraseButtons();
    }

    private void updateFilter() {
        String query = searchField == null ? "" : searchField.getValue().trim().toLowerCase(Locale.ROOT);
        filtered.clear();
        for (String phrase : NothingLeftCommand.getTextSuggestions()) {
            if (query.isEmpty() || phrase.toLowerCase(Locale.ROOT).contains(query)) filtered.add(phrase);
        }
        int maxPage = Math.max(0, (filtered.size() - 1) / PAGE_SIZE);
        page = Math.min(page, maxPage);
    }

    private void refreshPhraseButtons() {
        if (searchField == null) return;
        updateFilter();
        for (int i = 0; i < phraseButtons.size(); i++) {
            int index = page * PAGE_SIZE + i;
            Button button = phraseButtons.get(i);
            if (index < filtered.size()) {
                String phrase = filtered.get(index);
                button.setMessage(new StringTextComponent(phrase));
                button.visible = true;
                button.active = true;
            } else {
                button.setMessage(StringTextComponent.EMPTY);
                button.visible = false;
                button.active = false;
            }
        }
        if (previousButton != null) previousButton.active = page > 0;
        if (nextButton != null) nextButton.active = (page + 1) * PAGE_SIZE < filtered.size();
    }

    private String getPhraseForSlot(int slot) {
        int index = page * PAGE_SIZE + slot;
        return index >= 0 && index < filtered.size() ? filtered.get(index) : "";
    }

    private void sendCommand(String command) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player != null && command != null && !command.isEmpty()) {
            minecraft.player.chat(command.startsWith("/") ? command : "/text " + command);
        }
        if (!command.startsWith("/skin ")) this.onClose();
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
        drawCenteredString(matrixStack, this.font, "Nothing_left — взаимодействие", this.width / 2, 10, 0xFFFFFF);
        NothingLeftEntity entity = findCompanion();
        if (entity == null) {
            drawCenteredString(matrixStack, this.font, "Компаньон не найден рядом", this.width / 2, 29, 0xFF7777);
        } else {
            drawCenteredString(matrixStack, this.font,
                    "Настроение: " + entity.getMood() + "/100   Усталость: " + entity.getFatiguePercent() + "%",
                    this.width / 2, 26, 0xFFFFFF);
            drawCenteredString(matrixStack, this.font,
                    "Отношение: " + entity.getRelationshipText(),
                    this.width / 2, 43, 0xDDDDDD);
            drawCenteredString(matrixStack, this.font,
                    "Занятие: " + entity.getCurrentActivityText() + "   Сумка: "
                            + entity.getInventoryUsedSlots() + "/27",
                    this.width / 2, 56, 0xDDDDDD);
        }
        if (skinButton != null) {
            String[] skinNames = {"Обычный NTL", "Billy", "Тянка", "Фурри-игрушка", "Маленький Ь"};
            skinButton.setMessage(new StringTextComponent("Скин: " +
                    (entity == null ? "—" : skinNames[entity.getSkinId()])));
            skinButton.active = entity != null;
        }
        int count = filtered.size();
        int pages = Math.max(1, (count + PAGE_SIZE - 1) / PAGE_SIZE);
        drawCenteredString(matrixStack, this.font,
                "Фразы: " + count + "   Страница: " + (page + 1) + "/" + pages,
                this.width / 2, 64, 0xAAAAAA);
        super.render(matrixStack, mouseX, mouseY, partialTicks);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
