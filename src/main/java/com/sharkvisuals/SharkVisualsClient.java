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

    private static boolean menuOpen = false;

    private static boolean keystrokes = true;
    private static boolean coordinates = true;
    private static boolean targetHud = true;
    private static boolean animations = true;

    private static int selected = 0;

    private static KeyBinding menuKey;
    private static KeyBinding upKey;
    private static KeyBinding downKey;
    private static KeyBinding selectKey;

    private static final String[] MODULES = {
        "Keystrokes",
        "Coordinates",
        "Target HUD",
        "Animations"
    };

    @Override
    public void onInitializeClient() {

        menuKey = registerKey(
            "key.sharkvisuals.menu",
            GLFW.GLFW_KEY_RIGHT_SHIFT
        );

        upKey = registerKey(
            "key.sharkvisuals.up",
            GLFW.GLFW_KEY_UP
        );

        downKey = registerKey(
            "key.sharkvisuals.down",
            GLFW.GLFW_KEY_DOWN
        );

        selectKey = registerKey(
            "key.sharkvisuals.select",
            GLFW.GLFW_KEY_ENTER
        );

        ClientTickEvents.END_CLIENT_TICK.register(client -> {

            while (menuKey.wasPressed()) {
                menuOpen = !menuOpen;
            }

            if (!menuOpen) return;

            while (upKey.wasPressed()) {
                selected = (selected - 1 + MODULES.length)
                    % MODULES.length;
            }

            while (downKey.wasPressed()) {
                selected = (selected + 1) % MODULES.length;
            }

            while (selectKey.wasPressed()) {
                toggleModule(selected);
            }
        });

        HudRenderCallback.EVENT.register((context, tickCounter) -> {
            renderHud(context);
        });
    }

    private static KeyBinding registerKey(String name, int key) {
        return KeyBindingHelper.registerKeyBinding(
            new KeyBinding(
                name,
                InputUtil.Type.KEYSYM,
                key,
                "category.sharkvisuals"
            )
        );
    }

    private static void renderHud(DrawContext context) {

        MinecraftClient client = MinecraftClient.getInstance();

        if (client.player == null) return;

        int sw = context.getScaledWindowWidth();
        int sh = context.getScaledWindowHeight();

        if (menuOpen) {
            renderMenu(context, sw, sh);
            return;
        }

        if (client.getDebugHud().shouldShowDebugHud()) return;

        int x = 8;
        int y = 8;

        context.fill(x, y, x + 150, y + 44, 0xD9101018);
        context.fill(x, y, x + 3, y + 44, 0xFF9B5CFF);

        context.drawText(
            client.textRenderer,
            Text.literal("SHARK VISUALS")
                .formatted(Formatting.LIGHT_PURPLE, Formatting.BOLD),
            x + 10, y + 7, 0xFFFFFFFF, false
        );

        context.drawText(
            client.textRenderer,
            Text.literal("FPS " + client.getCurrentFps()),
            x + 10, y + 25, 0xFFFFFFFF, false
        );

        int ping = 0;

        if (client.getNetworkHandler() != null) {
            var entry = client.getNetworkHandler()
                .getPlayerListEntry(client.player.getUuid());

            if (entry != null) ping = entry.getLatency();
        }

        context.drawText(
            client.textRenderer,
            Text.literal("PING " + ping + " ms"),
            x + 75, y + 25, 0xFFB7AFC5, false
        );
    }

    private static void renderMenu(
        DrawContext context, int sw, int sh
    ) {

        MinecraftClient client = MinecraftClient.getInstance();

        int x = (sw - 220) / 2;
        int y = (sh - 180) / 2;

        context.fill(0, 0, sw, sh, 0x90000000);

        context.fill(x, y, x + 220, y + 180, 0xF510101A);
        context.fill(x, y, x + 220, y + 3, 0xFF9B5CFF);

        context.drawText(
            client.textRenderer,
            Text.literal("SHARK MENU")
                .formatted(Formatting.LIGHT_PURPLE, Formatting.BOLD),
            x + 12, y + 12, 0xFFFFFFFF, false
        );

        context.drawText(
            client.textRenderer,
            Text.literal("ARROWS: MOVE | ENTER: TOGGLE")
                .formatted(Formatting.GRAY),
            x + 12, y + 27, 0xFFB7AFC5, false
        );

        for (int i = 0; i < MODULES.length; i++) {

            int rowY = y + 48 + i * 27;

            int color = i == selected
                ? 0xFF49305F
                : 0xFF191923;

            context.fill(
                x + 10, rowY,
                x + 210, rowY + 23,
                color
            );

            boolean enabled = getModuleState(i);

            context.drawText(
                client.textRenderer,
                Text.literal(MODULES[i]),
                x + 18, rowY + 7,
                0xFFFFFFFF, false
            );

            context.drawText(
                client.textRenderer,
                Text.literal(enabled ? "ON" : "OFF"),
                x + 177, rowY + 7,
                enabled ? 0xFF55FF99 : 0xFFFF5555,
                false
            );
        }

        context.drawText(
            client.textRenderer,
            Text.literal("RIGHT SHIFT: CLOSE"),
            x + 12, y + 160,
            0xFFB7AFC5, false
        );
    }

    private static boolean getModuleState(int index) {
        switch (index) {
            case 0: return keystrokes;
            case 1: return coordinates;
            case 2: return targetHud;
            case 3: return animations;
            default: return false;
        }
    }

    private static void toggleModule(int index) {
        switch (index) {
            case 0: keystrokes = !keystrokes; break;
            case 1: coordinates = !coordinates; break;
            case 2: targetHud = !targetHud; break;
            case 3: animations = !animations; break;
        }
    }
                   }
                             
