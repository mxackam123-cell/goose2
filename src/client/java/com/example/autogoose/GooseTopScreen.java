package com.example.autotrigger;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public class GooseTopScreen extends Screen {

    private boolean waitingForKey = false;
    private Button keyBindButton;
    private Button toggleButton;

    public GooseTopScreen() {
        super(Component.literal("GooseTop — Настройка автоатаки"));
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int centerY = this.height / 2;

        // Кнопка включения/выключения мода
        this.toggleButton = Button.builder(getToggleText(), button -> {
            AutoTriggerClient.enabled = !AutoTriggerClient.enabled;
            button.setMessage(getToggleText());
        }).bounds(centerX - 100, centerY - 30, 200, 20).build();

        // Кнопка выбора клавиши для удержания
        this.keyBindButton = Button.builder(getKeyBindText(), button -> {
            this.waitingForKey = true;
            button.setMessage(Component.literal("§e> Нажмите любую клавишу или кнопку мыши <"));
        }).bounds(centerX - 100, centerY, 200, 20).build();

        // Кнопка закрытия меню
        Button doneButton = Button.builder(Component.literal("Готово"), button -> {
            this.onClose();
        }).bounds(centerX - 100, centerY + 35, 200, 20).build();

        this.addRenderableWidget(this.toggleButton);
        this.addRenderableWidget(this.keyBindButton);
        this.addRenderableWidget(doneButton);
    }

    private Component getToggleText() {
        return Component.literal("Статус: " + (AutoTriggerClient.enabled ? "§aВКЛЮЧЕН" : "§cВЫКЛЮЧЕН"));
    }

    private Component getKeyBindText() {
        return Component.literal("Кнопка удержания: §b" + AutoTriggerClient.holdKey.getDisplayName().getString());
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (this.waitingForKey) {
            if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
                // Escape отменяет выбор, не закрывая само меню
                this.waitingForKey = false;
                this.keyBindButton.setMessage(getKeyBindText());
                return true;
            }
            AutoTriggerClient.holdKey = InputConstants.getKey(keyCode, scanCode);
            this.waitingForKey = false;
            this.keyBindButton.setMessage(getKeyBindText());
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (this.waitingForKey) {
            AutoTriggerClient.holdKey = InputConstants.Type.MOUSE.getOrCreate(button);
            this.waitingForKey = false;
            this.keyBindButton.setMessage(getKeyBindText());
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        super.render(graphics, mouseX, mouseY, delta);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, this.height / 2 - 60, 0xFFFFFF);
    }
}
