package com.example.shadow.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
public class ConfigClient implements ClientModInitializer {

	private static KeyMapping OPEN_CONFIG;

	@Override
	public void onInitializeClient() {
		OPEN_CONFIG = KeyBindingHelper.registerKeyBinding(new KeyMapping(
				"key.shadow.config", InputConstants.Type.KEYSYM, 79, "key.categories.misc"));
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (OPEN_CONFIG.consumeClick()) {
				client.setScreen(new ConfigConfigScreen());
			}
		});
	}
}
