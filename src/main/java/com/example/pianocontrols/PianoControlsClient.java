package com.example.pianocontrols;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

/**
 * Maps detected piano notes from the microphone to movement input.
 */
public class PianoControlsClient implements ClientModInitializer {
    public static final String MOD_ID = "pianocontrols";

    private static final KeyBinding TOGGLE_KEY = KeyBindingHelper.registerKeyBinding(
            new KeyBinding("key.pianocontrols.toggle", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_P,
                    "category.pianocontrols.controls")
    );

    private final PianoInputEngine inputEngine = new PianoInputEngine();
    private boolean enabled;

    @Override
    public void onInitializeClient() {
        inputEngine.start();

        ClientTickEvents.END_CLIENT_TICK.register(this::onClientTick);
    }

    private void onClientTick(MinecraftClient client) {
        while (TOGGLE_KEY.wasPressed()) {
            enabled = !enabled;
            if (client.player != null) {
                client.player.sendMessage(Text.literal("Piano movement " + (enabled ? "enabled" : "disabled")), true);
            }
            if (!enabled) {
                releaseAllMovementKeys(client);
            }
        }

        if (!enabled || client.player == null || client.currentScreen != null) {
            releaseAllMovementKeys(client);
            return;
        }

        PianoCommand command = inputEngine.getCurrentCommand();
        applyMovement(client, command);
    }

    private void applyMovement(MinecraftClient client, PianoCommand command) {
        client.options.forwardKey.setPressed(command.forward());
        client.options.backKey.setPressed(command.backward());
        client.options.leftKey.setPressed(command.left());
        client.options.rightKey.setPressed(command.right());
        client.options.jumpKey.setPressed(command.jump());
    }

    private void releaseAllMovementKeys(MinecraftClient client) {
        client.options.forwardKey.setPressed(false);
        client.options.backKey.setPressed(false);
        client.options.leftKey.setPressed(false);
        client.options.rightKey.setPressed(false);
        client.options.jumpKey.setPressed(false);
    }
}
