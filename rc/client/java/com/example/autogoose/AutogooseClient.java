package com.example.autotrigger;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import org.lwjgl.glfw.GLFW;

public class AutoTriggerClient implements ClientModInitializer {

    // По умолчанию выбрана левая кнопка Alt (можно сменить через /goosetop)
    public static InputConstants.Key holdKey = InputConstants.Type.KEYSYM.getOrCreate(GLFW.GLFW_KEY_LEFT_ALT);
    public static boolean enabled = true;
    private static boolean openMenuNextTick = false;

    @Override
    public void onInitializeClient() {
        // Регистрируем клиентскую команду /goosetop
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            dispatcher.register(ClientCommandManager.literal("goosetop")
                    .executes(context -> {
                        // Ставим флаг, чтобы меню открылось на следующем тике после закрытия чата
                        openMenuNextTick = true;
                        return 1;
                    })
            );
        });

        // Основной цикл проверки каждый тик
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            // Открываем меню настроек, если была введена команда /goosetop
            if (openMenuNextTick) {
                openMenuNextTick = false;
                client.setScreen(new GooseTopScreen());
                return;
            }

            if (client.player == null || client.level == null || !enabled) {
                return;
            }

            // Не атакуем, если открыто любое окно (инвентарь, чат, меню настроек)
            if (client.screen != null || !client.player.isAlive() || client.player.isSpectator()) {
                return;
            }

            // Проверяем, зажата ли выбранная пользователем кнопка (клавиатура или мышь)
            if (!isHoldKeyDown(client)) {
                return;
            }

            // Ждём 100% восстановления шкалы удара (чтобы меч/топор полностью поднялись)
            if (client.player.getAttackStrengthScale(0.0F) < 1.0F) {
                return;
            }

            // Проверяем цель под прицелом
            HitResult hit = client.hitResult;
            if (hit != null && hit.getType() == HitResult.Type.ENTITY) {
                Entity target = ((EntityHitResult) hit).getEntity();

                if (target instanceof LivingEntity living && living.isAlive() && target != client.player) {
                    if (client.gameMode != null) {
                        client.gameMode.attack(client.player, target);
                        client.player.swing(InteractionHand.MAIN_HAND);
                    }
                }
            }
        });
    }

    // Универсальная проверка удержания как клавиши клавиатуры, так и кнопки мыши
    private static boolean isHoldKeyDown(Minecraft client) {
        long window = client.getWindow().getWindow();
        int code = holdKey.getValue();

        if (holdKey.getType() == InputConstants.Type.MOUSE) {
            return GLFW.glfwGetMouseButton(window, code) == GLFW.GLFW_PRESS;
        } else if (holdKey.getType() == InputConstants.Type.KEYSYM) {
            return InputConstants.isKeyDown(window, code);
        }
        return false;
    }
}
