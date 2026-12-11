package com.autocart.client;

import com.autocart.AutoCartMod;
import com.autocart.ConfigPayload;
import com.mojang.blaze3d.platform.InputConstants;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class AutoCartClient implements ClientModInitializer {
    public static KeyMapping openMenu;

    @Override
    public void onInitializeClient() {
        ClientConfig.load();

        KeyMapping.Category category =
                KeyMapping.Category.register(Identifier.fromNamespaceAndPath(AutoCartMod.MOD_ID, "main"));
        openMenu = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.autocart.menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, category));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenu.consumeClick()) {
                if (client.screen == null && client.player != null) {
                    client.setScreen(new AutoCartScreen());
                }
            }
        });

        // Beim Beitreten Einstellungen an den Server schicken
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> ClientConfig.sync());
    }

    public static boolean serverHasMod() {
        return net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.canSend(ConfigPayload.TYPE);
    }
}
