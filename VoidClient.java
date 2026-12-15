package dev.voidclient;

import dev.voidclient.config.ConfigManager;
import dev.voidclient.gui.ClickGuiScreen;
import dev.voidclient.module.ModuleManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public final class VoidClient implements ClientModInitializer {
    private boolean rightShiftWasDown;

    @Override
    public void onInitializeClient() {
        ModuleManager.init();
        ConfigManager.loadActive();
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.getWindow() == null) return;
            boolean down = org.lwjgl.glfw.GLFW.glfwGetKey(
                client.getWindow().handle(),
                org.lwjgl.glfw.GLFW.GLFW_KEY_RIGHT_SHIFT
            ) == org.lwjgl.glfw.GLFW.GLFW_PRESS;
            if (down && !rightShiftWasDown && client.screen == null) {
                client.setScreen(new ClickGuiScreen());
            }
            rightShiftWasDown = down;
        });
    }
}
