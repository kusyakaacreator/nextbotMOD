package com.ultimateescape.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Client-side form that sends profile management commands to the authoritative server. */
public final class NextbotEditorScreen extends Screen {
    private EditBox idField, nameField, speedField, damageField, widthField, heightField;
    private String status = "Профиль сохраняется на сервере через команду /nextbot";

    public NextbotEditorScreen() { super(Component.literal("Nextbot: Ultimate Escape — редактор")); }

    @Override
    protected void init() {
        int left = this.width / 2 - 155;
        int y = 42;
        idField = field(left, y, "ID (латиница)", "default"); y += 37;
        nameField = field(left, y, "Имя Nextbot", "Nextbot"); y += 37;
        speedField = field(left, y, "Скорость (0.1–4.0)", "1.0"); y += 37;
        damageField = field(left, y, "Урон (0–1000)", "1000"); y += 37;
        widthField = field(left, y, "Ширина (0.25–4.0)", "1.0"); y += 37;
        heightField = field(left, y, "Высота (0.5–6.0)", "2.0");

        int buttonY = Math.min(this.height - 54, y + 39);
        addRenderableWidget(Button.builder(Component.literal("Сохранить профиль"), b -> saveProfile())
                .bounds(left, buttonY, 150, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Призвать"), b -> { String id = safeId(); if (id.isEmpty()) status = "Сначала укажи корректный ID"; else runCommand("nextbot spawn " + id); })
                .bounds(left + 158, buttonY, 90, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Список"), b -> runCommand("nextbot list"))
                .bounds(left + 254, buttonY, 56, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Настройки паркура"), b -> Minecraft.getInstance().setScreen(new ParkourSettingsScreen()))
                .bounds(left, buttonY + 24, 150, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Закрыть"), b -> onClose())
                .bounds(this.width / 2 - 45, this.height - 27, 90, 20).build());
    }

    private EditBox field(int x, int y, String hint, String initial) {
        EditBox box = new EditBox(this.font, x, y, 310, 20, Component.literal(hint));
        box.setMaxLength(64);
        box.setValue(initial);
        box.setHint(Component.literal(hint));
        addRenderableWidget(box);
        return box;
    }

    private String safeId() {
        String value = idField.getValue().trim().toLowerCase(java.util.Locale.ROOT);
        return value.matches("[a-z0-9_-]{1,32}") ? value : "";
    }

    private void saveProfile() {
        try {
            String id = safeId();
            if (id.isEmpty()) throw new IllegalArgumentException("ID: a-z, 0-9, _ или -, до 32 символов");
            String name = nameField.getValue().trim();
            if (name.isEmpty()) throw new IllegalArgumentException("Укажи имя профиля");
            double speed = Double.parseDouble(speedField.getValue().trim());
            float damage = Float.parseFloat(damageField.getValue().trim());
            float width = Float.parseFloat(widthField.getValue().trim());
            float height = Float.parseFloat(heightField.getValue().trim());
            if (!Double.isFinite(speed) || !Float.isFinite(damage) || !Float.isFinite(width) || !Float.isFinite(height) || speed < 0.1 || speed > 4.0 || damage < 0 || damage > 1000 || width < 0.25 || width > 4 || height < 0.5 || height > 6)
                throw new IllegalArgumentException("Проверь диапазоны числовых параметров");
            String quotedName = "\"" + name.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
            runCommand("nextbot create " + id + " " + quotedName + " " + speed + " " + damage + " " + width + " " + height);
            status = "Команда сохранения отправлена: " + id;
        } catch (RuntimeException ex) {
            status = "Ошибка ввода: " + ex.getMessage();
        }
    }

    private void runCommand(String command) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.player.connection == null) {
            status = "Нет подключения к миру";
            return;
        }
        mc.player.connection.sendCommand(command);
        status = "Отправлено: /" + command;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, 14, 0xFFFFFF);
        int left = this.width / 2 - 155;
        graphics.drawString(this.font, "ID профиля", left, 31, 0xD0D0D0, false);
        graphics.drawString(this.font, "Отображаемое имя", left, 68, 0xD0D0D0, false);
        graphics.drawString(this.font, "Скорость преследования", left, 105, 0xD0D0D0, false);
        graphics.drawString(this.font, "Урон при касании", left, 142, 0xD0D0D0, false);
        graphics.drawString(this.font, "Ширина изображения", left, 179, 0xD0D0D0, false);
        graphics.drawString(this.font, "Высота изображения", left, 216, 0xD0D0D0, false);
        super.render(graphics, mouseX, mouseY, partialTick);
        graphics.drawCenteredString(this.font, status, this.width / 2, this.height - 42, 0xE0E0E0);
        graphics.drawCenteredString(this.font, "Текстура: config/ultimateescape/textures/<id>.png", this.width / 2, this.height - 68, 0xB0B0B0);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
