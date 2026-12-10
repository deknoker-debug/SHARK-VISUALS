package com.sharkvisuals;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import org.lwjgl.glfw.GLFW;

public class SharkVisualsClient implements ClientModInitializer {

    private static int position = 0;

    private static final String[] POSITIONS = {
        "TOP LEFT",
        "TOP RIGHT",
        "BOTTOM LEFT",
        "BOTTOM RIGHT",
        "TOP CENTER",
        "BOTTOM CENTER"
    };

    private static KeyBinding changePositionKey;

    @Override
    public void onInitializeClient() {

        changePositionKey = KeyBindingHelper.registerKeyBinding(
            new KeyBinding(
                "key.sharkvisuals.position",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "category.sharkvisuals"
            )
        );

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (changePositionKey.wasPressed()) {
                position = (position + 1) % POSITIONS.length;

                if (client.player != null) {
                    client.player.sendMessage(
                        Text.literal("SHARK VISUALS: " + POSITIONS[position])
                            .formatted(Formatting.LIGHT_PURPLE),
                        true
                    );
                }
            }
        });

        HudRenderCallback.EVENT.register((drawContext, tickCounter) -> {
            renderHud(drawContext);
        });
    }

    private static void renderHud(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();

        if (client.player == null || client.getDebugHud().shouldShowDebugHud()) {
            return;
        }

        int screenWidth = context.getScaledWindowWidth();
        int screenHeight = context.getScaledWindowHeight();

        int boxWidth = 142;
        int boxHeight = 42;
        int margin = 8;

        int x;
        int y;

        switch (position) {
            case 1:
                x = screenWidth - boxWidth - margin;
                y = margin;
                break;
            case 2:
                x = margin;
                y = screenHeight - boxHeight - margin;
                break;
            case 3:
                x = screenWidth - boxWidth - margin;
                y = screenHeight - boxHeight - margin;
                break;
            case 4:
                x = (screenWidth - boxWidth) / 2;
                y = margin;
                break;
            case 5:
                x = (screenWidth - boxWidth) / 2;
                y = screenHeight - boxHeight - margin;
                break;
            default:
                x = margin;
                y = margin;
                break;
        }

        int background = 0xD9101018;
        int purple = 0xFF9B5CFF;
        int white = 0xFFFFFFFF;
        int muted = 0xFFB7AFC5;

        context.fill(x, y, x + boxWidth, y + boxHeight, background);
        context.fill(x, y, x + 3, y + boxHeight, purple);
        context.fill(x + 10, y + 9, x + 18, y + 17, purple);

        context.drawText(
            client.textRenderer,
            Text.literal("SHARK").formatted(Formatting.WHITE, Formatting.BOLD),
            x + 23, y + 7, white, false
        );

        context.drawText(
            client.textRenderer,
            Text.literal("VISUALS").formatted(Formatting.LIGHT_PURPLE, Formatting.BOLD),
            x + 61, y + 7, purple, false
        );

        int fps = MinecraftClient.getCurrentFps();
        int ping = client.getNetworkHandler() != null
            && client.getNetworkHandler().getPlayerListEntry(client.player.getUuid()) != null
            ? client.getNetworkHandler()
                .getPlayerListEntry(client.player.getUuid())
                .getLatency()
            : 0;

        context.drawText(
            client.textRenderer,
            Text.literal("FPS  " + fps).formatted(Formatting.WHITE),
            x + 10, y + 25, white, false
        );

        context.drawText(
            client.textRenderer,
            Text.literal("PING  " + ping + " ms").formatted(Formatting.GRAY),
            x + 75, y + 25, muted, false
        );
    }
                  }
