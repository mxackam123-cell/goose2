package com.example.autotrigger;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import org.lwjgl.glfw.GLFW;

public class AutoTriggerClient implements ClientModInitializer {

    private static boolean enabled = true;
    private static KeyMapping toggleKey;

    @Override
    public void onInitializeClient() {
        // Регистрируем клавишу R для включения/выключения мода в игре
        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.autotrigger.toggle",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_R,
                "category.autotrigger"
        ));

        // Проверяем каждый клиентский тик (20 раз в секунду)
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.level == null) {
                return;
            }

            // Переключение по нажатию клавиши R
            while (toggleKey.consumeClick()) {
                enabled = !enabled;
                client.player.displayClientMessage(
                        Component.literal("Автоатака: " + (enabled ? "§aВКЛ" : "§cВЫКЛ")),
                        true
                );
            }

            if (!enabled) {
                return;
            }

            // Не атакуем, если открыт инвентарь/чат или игрок мёртв/в режиме наблюдателя
            if (client.screen != null || !client.player.isAlive() || client.player.isSpectator()) {
                return;
            }

            // Ждём полного восстановления шкалы удара (1.0F = 100%, меч/топор полностью подняты)
            if (client.player.getAttackStrengthScale(0.0F) < 1.0F) {
                return;
            }

            // Проверяем, наведён ли прицел на сущность
            HitResult hit = client.hitResult;
            if (hit != null && hit.getType() == HitResult.Type.ENTITY) {
                Entity target = ((EntityHitResult) hit).getEntity();

                // Бьём только живых существ (игроков, враждебных и мирных мобов), исключая себя и стойки/лодки
                if (target instanceof LivingEntity living && living.isAlive() && target != client.player) {
                    if (client.gameMode != null) {
                        client.gameMode.attack(client.player, target);
                        client.player.swing(InteractionHand.MAIN_HAND);
                    }
                }
            }
        });
    }
}
