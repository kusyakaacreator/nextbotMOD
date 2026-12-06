package com.ultimateescape.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Per-player parkour ability toggles. The server stores each toggle in player persistent data. */
public final class ParkourSettingsScreen extends Screen {
    private static final String[][] ABILITIES = {
        {"Dash", "dash"},
        {"Wall Jump", "wall_jump"},
        {"Wall Bounce", "wall_bounce"},
        {"Double Jump", "double_jump"},
        {"Slide", "slide"},
        {"Wall Run", "wall_run"},
        {"Speed Boost", "boost"},
        {"Air Control", "air_control"}
    };

    public ParkourSettingsScreen() {
        super(Component.literal("Nextbot: Ultimate Escape — паркур"));
    }

    @Override
    protected void init() {
        int left = this.width / 2 - 105;
        int y = 48;
        for (String[] ability : ABILITIES) {
            String display = ability[0];
            String id = ability[1];
            addRenderableWidget(Button.builder(Component.literal("Переключить: " + display), button -> sendToggle(id))
                .bounds(left, y, 210, 22).build());
            y += 31;
        }
        addRenderableWidget(Button.builder(Component.literal("Назад"), button -> Minecraft.getInstance().setScreen(new NextbotEditorScreen()))
            .bounds(this.width / 2 - 50, this.height - 30, 100, 20).build());
    }

    private void sendToggle(String ability) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.player.connection == null) return;
        mc.player.connection.sendCommand("nextbot parkour " + ability);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, 18, 0xFFFFFF);
        graphics.drawCenteredString(this.font, "Нажатие переключает способность на сервере для вашего игрока", this.width / 2, 34, 0xB8B8B8);
        super.render(graphics, mouseX, mouseY, partialTick);
        graphics.drawCenteredString(this.font, "Текущее состояние сервер сообщит в чате", this.width / 2, this.height - 43, 0xD0D0D0);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
